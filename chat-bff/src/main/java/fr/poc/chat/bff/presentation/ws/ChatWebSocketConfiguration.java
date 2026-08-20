package fr.poc.chat.bff.presentation.ws;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * STOMP endpoint offered to the browsers.
 */
@Configuration
@EnableWebSocketMessageBroker
public class ChatWebSocketConfiguration implements WebSocketMessageBrokerConfigurer {

    /** Path of the WebSocket handshake; it goes through the Spring Security filter chain. */
    public static final String ENDPOINT = "/ws-chat";

    /** Prefix of the destinations routed to {@code @MessageMapping} methods. */
    public static final String APPLICATION_PREFIX = "/app";

    /**
     * Publishes {@code /ws-chat}, without SockJS: a native WebSocket is enough for the browsers
     * this POC targets, and it keeps the handshake a plain, session-authenticated GET.
     *
     * @param registry the endpoint registry
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint(ENDPOINT);
    }

    /**
     * {@code /topic} carries the broadcast conversation, {@code /queue} the per-user errors.
     *
     * @param registry the broker registry
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes(APPLICATION_PREFIX);
        registry.enableSimpleBroker("/topic", "/queue");
    }
}
