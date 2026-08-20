package fr.poc.chat.adapter.infrastructure.bootstrap;

import fr.poc.chat.adapter.application.usecase.ProvisionChatSpaceUseCase;
import fr.poc.chat.adapter.application.usecase.RelayRoomEventsUseCase;
import fr.poc.chat.adapter.domain.model.RoomId;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Drives the two background concerns of the adapter: provisioning the homeserver at boot
 * (it may still be starting up, hence the retries) then pumping its timeline forever.
 */
@Component
public class MatrixRelayRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(MatrixRelayRunner.class);
    private static final long RETRY_DELAY_MILLIS = 3_000L;

    private final ProvisionChatSpaceUseCase provisionChatSpace;
    private final RelayRoomEventsUseCase relayRoomEvents;
    private final AtomicBoolean running = new AtomicBoolean(true);

    private Thread relayThread;

    /**
     * @param provisionChatSpace prepares the homeserver
     * @param relayRoomEvents    drains its timeline, one round per call
     */
    public MatrixRelayRunner(ProvisionChatSpaceUseCase provisionChatSpace, RelayRoomEventsUseCase relayRoomEvents) {
        this.provisionChatSpace = provisionChatSpace;
        this.relayRoomEvents = relayRoomEvents;
    }

    /**
     * Starts the relay on its own daemon thread, so that a homeserver that is slow to boot never
     * delays the readiness of the micro-service.
     *
     * @param args the application arguments, unused
     */
    @Override
    public void run(ApplicationArguments args) {
        relayThread = new Thread(this::provisionThenRelay, "matrix-relay");
        relayThread.setDaemon(true);
        relayThread.start();
    }

    private void provisionThenRelay() {
        while (running.get()) {
            try {
                RoomId room = provisionChatSpace.handle();
                LOGGER.info("Chat space ready on room {}", room.value());
                break;
            } catch (RuntimeException exception) {
                LOGGER.warn("Homeserver not ready yet ({}), retrying in {} ms",
                        exception.getMessage(), RETRY_DELAY_MILLIS);
                if (!sleep()) {
                    return;
                }
            }
        }

        while (running.get()) {
            try {
                relayRoomEvents.pumpOnce();
            } catch (RuntimeException exception) {
                LOGGER.warn("Sync round failed ({}), retrying in {} ms",
                        exception.getMessage(), RETRY_DELAY_MILLIS);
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
     * Interrupts the relay so that a shutdown is not held back by a sync call in flight.
     */
    @PreDestroy
    public void stop() {
        running.set(false);
        if (relayThread != null) {
            relayThread.interrupt();
        }
    }
}
