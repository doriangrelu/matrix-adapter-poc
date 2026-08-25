package fr.poc.chat.adapter.infrastructure.bootstrap;

import fr.poc.chat.adapter.application.usecase.ProvisionChatUsersUseCase;
import fr.poc.chat.adapter.application.usecase.RelayUserEventsUseCase;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Drives the background concerns of the adapter: registering the chat users at boot (the
 * homeserver may still be starting, hence the retries) then draining one Matrix timeline per user.
 *
 * <p>One thread per user is what makes multi-room work without any routing logic: whatever appears
 * in a user's sync is, by construction, something Matrix decided they may see.
 */
@Component
public class MatrixRelayRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(MatrixRelayRunner.class);
    private static final long RETRY_DELAY_MILLIS = 3_000L;

    private final ProvisionChatUsersUseCase provisionChatUsers;
    private final RelayUserEventsUseCase relayUserEvents;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final List<Thread> relayThreads = new ArrayList<>();

    private Thread supervisor;

    /**
     * @param provisionChatUsers registers the chat users on the homeserver
     * @param relayUserEvents    drains one user's timeline, one round per call
     */
    public MatrixRelayRunner(ProvisionChatUsersUseCase provisionChatUsers,
                             RelayUserEventsUseCase relayUserEvents) {
        this.provisionChatUsers = provisionChatUsers;
        this.relayUserEvents = relayUserEvents;
    }

    /**
     * Starts provisioning on its own daemon thread, so that a homeserver slow to boot never delays
     * the readiness of the micro-service.
     *
     * @param args the application arguments, unused
     */
    @Override
    public void run(ApplicationArguments args) {
        supervisor = new Thread(this::provisionThenRelay, "matrix-relay-supervisor");
        supervisor.setDaemon(true);
        supervisor.start();
    }

    private void provisionThenRelay() {
        List<String> users = List.of();
        while (running.get()) {
            try {
                users = provisionChatUsers.handle();
                LOGGER.info("Chat users ready: {}", users);
                break;
            } catch (RuntimeException exception) {
                LOGGER.warn("Homeserver not ready yet ({}), retrying in {} ms",
                        exception.getMessage(), RETRY_DELAY_MILLIS);
                if (!sleep()) {
                    return;
                }
            }
        }

        for (String localpart : users) {
            Thread relay = new Thread(() -> relayLoop(localpart), "matrix-relay-" + localpart);
            relay.setDaemon(true);
            relayThreads.add(relay);
            relay.start();
        }
    }

    private void relayLoop(String localpart) {
        while (running.get()) {
            try {
                relayUserEvents.pumpOnce(localpart);
            } catch (RuntimeException exception) {
                LOGGER.warn("Sync round failed for {} ({}), retrying in {} ms",
                        localpart, exception.getMessage(), RETRY_DELAY_MILLIS);
                if (!sleep()) {
                    return;
                }
            }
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
     * Interrupts every relay so that a shutdown is not held back by a sync call in flight.
     */
    @PreDestroy
    public void stop() {
        running.set(false);
        if (supervisor != null) {
            supervisor.interrupt();
        }
        relayThreads.forEach(Thread::interrupt);
    }
}
