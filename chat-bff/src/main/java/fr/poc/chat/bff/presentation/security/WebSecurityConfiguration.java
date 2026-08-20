package fr.poc.chat.bff.presentation.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * HTTP security of the BFF: form login over two in-memory users, everything else authenticated.
 * The WebSocket handshake goes through this chain too, which is how the STOMP session inherits
 * the authenticated principal.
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
     * The two POC identities, in memory. Their user names double as Matrix localparts, which is
     * what lets the adapter act on their behalf without any identity mapping.
     *
     * @return the in-memory user store
     */
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails alice = User.withUsername(ChatUsers.ALICE)
                .password("{noop}alice123")
                .roles("USER")
                .build();
        UserDetails bob = User.withUsername(ChatUsers.BOB)
                .password("{noop}bob123")
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(alice, bob);
    }
}
