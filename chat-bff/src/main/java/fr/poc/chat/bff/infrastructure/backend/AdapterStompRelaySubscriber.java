package fr.poc.chat.bff.infrastructure.backend;

import fr.poc.chat.bff.application.usecase.BroadcastIncomingMessageUseCase;
import fr.poc.chat.bff.infrastructure.config.ChatAdapterProperties;
import fr.poc.chat.bff.presentation.security.ChatUsers;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;

/**
 * STOMP client subscribing to the adapter: every message the homeserver confirms travels
 * adapter -> BFF -> browsers, entirely over STOMP.
 */
@Component
public class AdapterStompRelaySubscriber {

    /** Destination the adapter broadcasts on. */
    public static final String ADAPTER_MESSAGES_TOPIC = "/topic/messages";
    private static final String SERVICE_TOKEN_HEADER = "X-Service-Token";

    private static final Logger LOGGER = LoggerFactory.getLogger(AdapterStompRelaySubscriber.class);

    private final WebSocketStompClient stompClient;
    private final ChatAdapterProperties properties;
    private final BroadcastIncomingMessageUseCase broadcastIncomingMessage;

    private volatile StompSession session;

    /**
     * @param stompClient              the STOMP client used to reach the adapter
     * @param properties               where the adapter lives and how to authenticate to it
     * @param broadcastIncomingMessage what to do with every message received
     */
    public AdapterStompRelaySubscriber(WebSocketStompClient stompClient,
                                       ChatAdapterProperties properties,
                                       BroadcastIncomingMessageUseCase broadcastIncomingMessage) {
        this.stompClient = stompClient;
        this.properties = properties;
        this.broadcastIncomingMessage = broadcastIncomingMessage;
    }

    /** Connects at boot and reconnects for as long as the adapter is not reachable. */
    @Scheduled(initialDelay = 2_000L, fixedDelay = 5_000L)
    public void ensureConnected() {
        if (session != null && session.isConnected()) {
            return;
        }
        StompHeaders connectHeaders = new StompHeaders();
        connectHeaders.add(SERVICE_TOKEN_HEADER, properties.serviceToken());
        stompClient.connectAsync(properties.websocketUrl(), new WebSocketHttpHeaders(),
                        connectHeaders, new RelaySessionHandler())
                .whenComplete((connected, failure) -> {
                    if (failure != null) {
                        LOGGER.warn("Adapter STOMP connection failed: {}", failure.getMessage());
                    } else {
                        session = connected;
                    }
                });
    }

    /**
     * Closes the session on shutdown so the adapter does not keep a dead subscriber around.
     */
    @PreDestroy
    public void disconnect() {
        if (session != null && session.isConnected()) {
            session.disconnect();
        }
    }

    private final class RelaySessionHandler extends StompSessionHandlerAdapter {

        @Override
        public void afterConnected(StompSession stompSession, StompHeaders connectedHeaders) {
            stompSession.subscribe(ADAPTER_MESSAGES_TOPIC, this);
            LOGGER.info("Subscribed to {} on the adapter", ADAPTER_MESSAGES_TOPIC);
        }

        @Override
        public Type getPayloadType(StompHeaders headers) {
            return AdapterMessagePayload.class;
        }

        /**
         * Messages authored by the relay account itself are dropped: it is a technical identity
         * that must never show up in the conversation.
         */
        @Override
        public void handleFrame(StompHeaders headers, Object payload) {
            if (payload instanceof AdapterMessagePayload message
                    && !ChatUsers.RELAY_LOCALPART.equals(message.senderLocalpart())) {
                broadcastIncomingMessage.handle(message.toDomain());
            }
        }

        @Override
        public void handleTransportError(StompSession stompSession, Throwable exception) {
            LOGGER.warn("Adapter STOMP transport error: {}", exception.getMessage());
        }
    }
}
