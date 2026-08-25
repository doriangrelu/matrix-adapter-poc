package fr.poc.chat.bff.presentation.ws;

import fr.poc.chat.bff.infrastructure.push.SimpMessagingChatPush;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.messaging.access.intercept.AuthorizationChannelInterceptor;
import org.springframework.security.messaging.access.intercept.MessageMatcherDelegatingAuthorizationManager;
import org.springframework.security.messaging.context.SecurityContextChannelInterceptor;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Spring Security applied to the STOMP channel.
 *
 * <p>Two interceptors, in this order:
 * <ol>
 *   <li>{@link SecurityContextChannelInterceptor} restores, on every frame, the principal
 *       authenticated during the HTTP handshake;</li>
 *   <li>{@link AuthorizationChannelInterceptor} then authorizes the frame against the rules
 *       below.</li>
 * </ol>
 * The order matters: without the first one, the second would only ever see an anonymous user.
 *
 * <p>Going multi-room changed nothing here, and that is the point. Because messages are delivered
 * on user destinations rather than on one topic per room, there is no {@code /topic/rooms/{id}}
 * subscription whose membership would have to be checked on every SUBSCRIBE frame: Spring resolves
 * {@code /user/**} against the session's own principal, so a user can only ever subscribe to their
 * own queue.
 *
 * <p>The interceptors are wired by hand rather than through {@code @EnableWebSocketSecurity}, whose
 * CSRF interceptor expects the token to be carried into the WebSocket session attributes — brittle
 * with a native WebSocket. The handshake is a same-origin, session-authenticated GET, and CSRF is
 * disabled for that path alone in
 * {@code fr.poc.chat.bff.presentation.security.WebSecurityConfiguration}.
 */
@Configuration
public class WebSocketSecurityConfiguration implements WebSocketMessageBrokerConfigurer {

    /**
     * Registers the security interceptors on the inbound channel.
     *
     * @param registration the channel registration
     */
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(
                new SecurityContextChannelInterceptor(),
                new AuthorizationChannelInterceptor(authorizationManager()));
    }

    /**
     * Destination rules, deny-all by default: a destination that is not listed cannot be reached,
     * so adding one is a deliberate act.
     *
     * @return the authorization manager guarding the channel
     */
    private AuthorizationManager<Message<?>> authorizationManager() {
        return MessageMatcherDelegatingAuthorizationManager.builder()
                // CONNECT, DISCONNECT, heartbeats: no destination, but an authenticated user is required.
                .nullDestMatcher().authenticated()
                .simpSubscribeDestMatchers("/user" + SimpMessagingChatPush.USER_MESSAGES_QUEUE,
                        "/user/queue/errors").authenticated()
                .simpDestMatchers(ChatWebSocketConfiguration.APPLICATION_PREFIX + "/**").authenticated()
                .anyMessage().denyAll()
                .build();
    }
}
