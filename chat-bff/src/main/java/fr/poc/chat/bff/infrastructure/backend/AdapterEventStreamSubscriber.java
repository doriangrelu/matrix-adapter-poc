package fr.poc.chat.bff.infrastructure.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.poc.chat.bff.application.usecase.DeliverIncomingMessageUseCase;
import fr.poc.chat.bff.infrastructure.config.ChatAdapterProperties;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

/**
 * Consomme le flux Server-Sent Events de l'adapter et remet chaque message à son destinataire.
 *
 * <p>Remplace le client STOMP que le BFF faisait tourner contre l'adapter. Le trafic est
 * unidirectionnel et de service à service : un broker, un modèle de session et un protocole
 * d'abonnement n'apportaient rien. Lire les lignes {@code data:} d'une réponse HTTP fait le même
 * travail avec le seul client du JDK. STOMP est conservé là où il est utile, entre ce service et
 * les navigateurs.
 */
@Component
public class AdapterEventStreamSubscriber implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdapterEventStreamSubscriber.class);
    private static final String SERVICE_TOKEN_HEADER = "X-Service-Token";
    private static final String DATA_PREFIX = "data:";
    private static final long RETRY_DELAY_MILLIS = 3_000L;

    private final ChatAdapterProperties properties;
    private final DeliverIncomingMessageUseCase deliverIncomingMessage;
    private final ObjectMapper objectMapper;
    // HTTP/1.1 est imposé : SSE est une réponse longue en chunked, et la négociation HTTP/2 par
    // défaut n'apporte rien ici tout en ajoutant un aller-retour à chaque reconnexion.
    private final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final AtomicBoolean running = new AtomicBoolean(true);

    private Thread streamThread;

    /**
     * @param properties             où se trouve l'adapter et comment s'authentifier auprès de lui
     * @param deliverIncomingMessage ce qu'il faut faire de chaque message reçu
     * @param objectMapper           désérialise les événements
     */
    public AdapterEventStreamSubscriber(ChatAdapterProperties properties,
                                        DeliverIncomingMessageUseCase deliverIncomingMessage,
                                        ObjectMapper objectMapper) {
        this.properties = properties;
        this.deliverIncomingMessage = deliverIncomingMessage;
        this.objectMapper = objectMapper;
    }

    /**
     * Démarre la consommation sur un fil démon, afin qu'un adapter lent à démarrer ne retarde
     * jamais la disponibilité du BFF.
     *
     * @param args les arguments de l'application, inutilisés
     */
    @Override
    public void run(ApplicationArguments args) {
        streamThread = new Thread(this::consumeForever, "adapter-event-stream");
        streamThread.setDaemon(true);
        streamThread.start();
    }

    /**
     * Se reconnecte tant que le service tourne : le flux expire volontairement, et l'adapter peut
     * redémarrer sous nos pieds.
     */
    private void consumeForever() {
        while (running.get()) {
            try {
                consumeOnce();
            } catch (Exception exception) {
                if (running.get()) {
                    LOGGER.warn("Adapter event stream interrupted ({}), reconnecting in {} ms",
                            exception.getMessage(), RETRY_DELAY_MILLIS);
                }
            }
            if (!sleep()) {
                return;
            }
        }
    }

    private void consumeOnce() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(properties.baseUrl() + "/api/v1/stream"))
                .header(SERVICE_TOKEN_HEADER, properties.serviceToken())
                .header("Accept", "text/event-stream")
                .GET()
                .build();

        HttpResponse<Stream<String>> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofLines());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Adapter answered " + response.statusCode());
        }
        LOGGER.info("Connected to the adapter event stream");
        response.body().filter(line -> line.startsWith(DATA_PREFIX)).forEach(this::onDataLine);
    }

    private void onDataLine(String line) {
        try {
            AdapterMessagePayload payload =
                    objectMapper.readValue(line.substring(DATA_PREFIX.length()).trim(),
                            AdapterMessagePayload.class);
            deliverIncomingMessage.handle(payload.recipient(), payload.toDomain());
        } catch (Exception exception) {
            LOGGER.warn("Unreadable event dropped: {}", exception.getMessage());
        }
    }

    private boolean sleep() {
        try {
            Thread.sleep(RETRY_DELAY_MILLIS);
            return true;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Cesse de consommer à l'arrêt, plutôt que de laisser la boucle de reconnexion lutter contre
     * l'extinction.
     */
    @PreDestroy
    public void stop() {
        running.set(false);
        if (streamThread != null) {
            streamThread.interrupt();
        }
    }
}