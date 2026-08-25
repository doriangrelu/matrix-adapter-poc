package fr.poc.chat.bff.presentation.ws;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Point d'entrée STOMP offert aux navigateurs.
 */
@Configuration
@EnableWebSocketMessageBroker
public class ChatWebSocketConfiguration implements WebSocketMessageBrokerConfigurer {

    /** Chemin du handshake WebSocket ; il traverse la chaîne de filtres Spring Security. */
    public static final String ENDPOINT = "/ws-chat";

    /** Préfixe des destinations routées vers les méthodes {@code @MessageMapping}. */
    public static final String APPLICATION_PREFIX = "/app";

    /**
     * Publie {@code /ws-chat}, sans SockJS : un WebSocket natif suffit aux navigateurs visés par ce
     * POC, et le handshake reste un simple GET authentifié par session.
     *
     * @param registry le registre des points d'entrée
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint(ENDPOINT);
    }

    /**
     * {@code /topic} porte les diffusions, {@code /queue} les messages et erreurs par utilisateur.
     *
     * @param registry le registre du broker
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes(APPLICATION_PREFIX);
        registry.enableSimpleBroker("/topic", "/queue");
    }
}