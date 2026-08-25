package fr.poc.chat.adapter.infrastructure.stream;

import fr.poc.chat.adapter.domain.model.UserChatEvent;
import fr.poc.chat.adapter.domain.port.UserEventPublisherPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Broadcasts the relayed messages as Server-Sent Events.
 *
 * <p>SSE replaces what used to be a second STOMP hop between the adapter and the BFF. The traffic
 * here is one-way and service-to-service, so a broker, a handshake and a session model were pure
 * overhead: a plain HTTP stream carries the same events, and the adapter no longer depends on
 * WebSocket at all. STOMP remains where it earns its keep — between the BFF and the browsers.
 *
 * <p>The list below holds live HTTP connections, not state: it is empty until a consumer connects
 * and is rebuilt on reconnection. Everything durable lives in the database or in Matrix.
 */
@Component
public class SseUserEventPublisher implements UserEventPublisherPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(SseUserEventPublisher.class);
    private static final String EVENT_NAME = "message";

    private final List<SseEmitter> subscribers = new CopyOnWriteArrayList<>();

    /**
     * Registers a consumer of the stream and removes it whenever the connection ends.
     *
     * @param timeoutMillis how long the stream may stay open before the consumer must reconnect
     * @return the emitter to hand back to the HTTP layer
     */
    public SseEmitter subscribe(long timeoutMillis) {
        SseEmitter emitter = new SseEmitter(timeoutMillis);
        emitter.onCompletion(() -> subscribers.remove(emitter));
        emitter.onTimeout(() -> subscribers.remove(emitter));
        emitter.onError(throwable -> subscribers.remove(emitter));
        subscribers.add(emitter);
        LOGGER.info("Event stream subscriber connected ({} active)", subscribers.size());
        return emitter;
    }

    @Override
    public void publish(UserChatEvent event) {
        UserChatEventPayload payload = UserChatEventPayload.from(event);
        for (SseEmitter emitter : subscribers) {
            try {
                emitter.send(SseEmitter.event().name(EVENT_NAME).data(payload));
            } catch (IOException | IllegalStateException exception) {
                // The consumer went away; it will reconnect and resume from its own state.
                subscribers.remove(emitter);
                emitter.completeWithError(exception);
            }
        }
    }
}
