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
 * Diffuse les messages relayés sous forme de Server-Sent Events.
 *
 * <p>SSE remplace ce qui était un second étage STOMP entre l'adapter et le BFF. Le trafic est ici
 * unidirectionnel et de service à service : un broker, un handshake et un modèle de session
 * étaient donc du pur surcoût. Un simple flux HTTP transporte les mêmes événements, et l'adapter
 * ne dépend plus du tout de WebSocket. STOMP reste là où il est utile, entre le BFF et les
 * navigateurs.
 *
 * <p>La liste ci-dessous contient des connexions HTTP vivantes, pas de l'état : elle est vide tant
 * qu'aucun consommateur ne s'est connecté, et se reconstruit à la reconnexion. Tout ce qui est
 * durable vit en base ou dans Matrix.
 */
@Component
public class SseUserEventPublisher implements UserEventPublisherPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(SseUserEventPublisher.class);
    private static final String EVENT_NAME = "message";

    private final List<SseEmitter> subscribers = new CopyOnWriteArrayList<>();

    /**
     * Enregistre un consommateur du flux et le retire dès que la connexion se termine.
     *
     * @param timeoutMillis la durée pendant laquelle le flux peut rester ouvert avant que le
     *                      consommateur doive se reconnecter
     * @return l'émetteur à rendre à la couche HTTP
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
                // Le consommateur a disparu ; il se reconnectera et reprendra depuis son propre état.
                subscribers.remove(emitter);
                emitter.completeWithError(exception);
            }
        }
    }
}