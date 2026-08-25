package fr.poc.chat.bff.presentation.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

/**
 * HTTP security of the BFF: form login over the accounts stored in PostgreSQL, everything else
 * authenticated.
 *
 * <p>The WebSocket handshake goes through this chain too, which is how the STOMP session inherits
 * the authenticated principal. HTTP sessions themselves are kept in the database by Spring Session,
 * so nothing about a logged-in user lives in the servlet container's memory.
 */
@Configuration
public class WebSecurityConfiguration {

    /**
     * @param http the chain being built
     * @return the configured chain
     * @throws Exception if the chain cannot be built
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
                // The STOMP handshake is a GET, so CSRF is not involved there; STOMP frames are
                // secured by the authorization rules of WebSocketSecurityConfiguration.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/ws-chat/**"))
                .build();
    }

    /**
     * Accounts come from the {@code users} and {@code authorities} tables, with bcrypt passwords.
     *
     * @param dataSource the shared PostgreSQL database
     * @return the JDBC backed user store
     */
    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }
}
