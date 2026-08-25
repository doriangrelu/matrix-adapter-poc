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
 * Consumes the Server-Sent Events stream of the adapter and hands each message to its recipient.
 *
 * <p>This replaces the STOMP client the BFF used to run against the adapter. The traffic is
 * one-way and service-to-service, so a broker, a session model and a subscription protocol bought
 * nothing: reading {@code data:} lines off an HTTP response does the same job with the JDK client
 * alone. STOMP is kept where it earns its keep — between this service and the browsers.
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
    // HTTP/1.1 is pinned: SSE is a long-lived chunked response, and the default HTTP/2
    // negotiation buys nothing here while adding an upgrade round trip to every reconnection.
    private final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final AtomicBoolean running = new AtomicBoolean(true);

    private Thread streamThread;

    /**
     * @param properties             where the adapter lives and how to authenticate to it
     * @param deliverIncomingMessage what to do with every message received
     * @param objectMapper           deserialises the event payloads
     */
    public AdapterEventStreamSubscriber(ChatAdapterProperties properties,
                                        DeliverIncomingMessageUseCase deliverIncomingMessage,
                                        ObjectMapper objectMapper) {
        this.properties = properties;
        this.deliverIncomingMessage = deliverIncomingMessage;
        this.objectMapper = objectMapper;
    }

    /**
     * Starts consuming on a daemon thread, so an adapter that is slow to boot never delays the
     * readiness of the BFF.
     *
     * @param args the application arguments, unused
     */
    @Override
    public void run(ApplicationArguments args) {
        streamThread = new Thread(this::consumeForever, "adapter-event-stream");
        streamThread.setDaemon(true);
        streamThread.start();
    }

    /**
     * Reconnects for as long as the service runs: the stream expires on purpose, and the adapter
     * may restart under us.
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
     * Stops consuming on shutdown instead of letting the reconnection loop fight the shutdown.
     */
    @PreDestroy
    public void stop() {
        running.set(false);
        if (streamThread != null) {
            streamThread.interrupt();
        }
    }
}
