package fr.poc.chat.bff.presentation.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

/**
 * Sécurité HTTP du BFF : authentification par formulaire sur les comptes stockés dans PostgreSQL,
 * tout le reste exigeant une session authentifiée.
 *
 * <p>Le handshake WebSocket traverse la même chaîne de filtres : c'est ainsi que la session STOMP
 * hérite du principal authentifié. Les sessions HTTP elles-mêmes sont conservées en base par
 * Spring Session, de sorte que rien concernant un utilisateur connecté ne vit dans la mémoire du
 * conteneur de servlets.
 */
@Configuration
public class WebSecurityConfiguration {

    /**
     * @param http la chaîne en cours de construction
     * @return la chaîne configurée
     * @throws Exception si la chaîne ne peut pas être construite
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/login", "/css/**", "/favicon.ico").permitAll()
                        .anyRequest().authenticated())
                .formLogin(login -> login
                        .loginPage("/login")
                        .defaultSuccessUrl("/chat", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                // Le handshake STOMP est un GET, le CSRF n'y intervient donc pas ; les trames STOMP
                // sont sécurisées par les règles d'autorisation de WebSocketSecurityConfiguration.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/ws-chat/**"))
                .build();
    }

    /**
     * Les comptes proviennent des tables {@code users} et {@code authorities}, mots de passe en
     * bcrypt.
     *
     * @param dataSource la base PostgreSQL partagée
     * @return le magasin d'utilisateurs adossé à JDBC
     */
    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }
}