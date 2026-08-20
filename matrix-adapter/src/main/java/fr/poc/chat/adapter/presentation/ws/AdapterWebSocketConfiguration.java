package fr.poc.chat.adapter.presentation.ws;

import fr.poc.chat.adapter.infrastructure.config.AdapterProperties;
import fr.poc.chat.adapter.presentation.security.ServiceTokenChannelInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Outbound STOMP endpoint of the adapter: the BFF connects here and subscribes to
 * {@code /topic/messages} to receive everything the relay reads from the homeserver.
 */
@Configuration
@EnableWebSocketMessageBroker
public class AdapterWebSocketConfiguration implements WebSocketMessageBrokerConfigurer {

    private final AdapterProperties properties;

    /**
     * @param properties holds the secret expected on CONNECT
     */
    public AdapterWebSocketConfiguration(AdapterProperties properties) {
        this.properties = properties;
    }

    /**
     * Publishes {@code /ws}. Origins are unrestricted because this endpoint is only reachable from
     * the internal network, and its callers are services rather than browsers.
     *
     * @param registry the endpoint registry
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*");
    }

    /**
     * The adapter only broadcasts, so an in-memory broker and no application prefix are enough:
     * commands come in over REST.
     *
     * @param registry the broker registry
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
    }

    /**
     * Applies the shared secret to the inbound channel.
     *
     * @param registration the channel registration
     */
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ServiceTokenChannelInterceptor(properties));
    }
}
