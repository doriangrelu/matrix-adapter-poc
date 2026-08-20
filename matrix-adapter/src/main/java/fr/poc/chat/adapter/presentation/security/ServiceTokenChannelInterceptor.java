package fr.poc.chat.adapter.presentation.security;

import fr.poc.chat.adapter.infrastructure.config.AdapterProperties;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;

/**
 * Same shared secret as the REST API, applied to the STOMP CONNECT frame so that only the BFF
 * can subscribe to the relayed messages.
 */
public class ServiceTokenChannelInterceptor implements ChannelInterceptor {

    private final String expectedToken;

    /**
     * @param properties holds the expected secret
     */
    public ServiceTokenChannelInterceptor(AdapterProperties properties) {
        this.expectedToken = properties.serviceToken();
    }

    /**
     * Checks the secret on CONNECT only: once a session is established it is known to be the BFF's,
     * and later frames need no further proof.
     *
     * @param message the incoming frame
     * @param channel the channel it travels on
     * @return the frame, unchanged, when it is allowed through
     * @throws IllegalArgumentException if a CONNECT frame carries no valid secret
     */
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())
                && !expectedToken.equals(accessor.getFirstNativeHeader(
                        ServiceTokenAuthenticationFilter.SERVICE_TOKEN_HEADER))) {
            throw new IllegalArgumentException("Invalid service token on STOMP CONNECT");
        }
        return message;
    }
}
