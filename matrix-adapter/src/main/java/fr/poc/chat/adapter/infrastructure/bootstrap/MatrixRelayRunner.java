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
 * Pilote les traitements de fond de l'adapter : enregistrer les utilisateurs du chat au démarrage
 * (le homeserver peut être encore en train de démarrer, d'où les tentatives répétées), puis
 * drainer une timeline Matrix par utilisateur.
 *
 * <p>Un fil d'exécution par utilisateur est ce qui rend le multi-salons possible sans aucune
 * logique de routage : ce qui apparaît dans la synchronisation d'un utilisateur est, par
 * construction, quelque chose que Matrix l'a autorisé à voir.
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
     * @param provisionChatUsers enregistre les utilisateurs du chat sur le homeserver
     * @param relayUserEvents    draine la timeline d'un utilisateur, un tour par appel
     */
    public MatrixRelayRunner(ProvisionChatUsersUseCase provisionChatUsers,
                             RelayUserEventsUseCase relayUserEvents) {
        this.provisionChatUsers = provisionChatUsers;
        this.relayUserEvents = relayUserEvents;
    }

    /**
     * Lance le provisionnement sur son propre fil démon, afin qu'un homeserver lent à démarrer ne
     * retarde jamais la disponibilité du micro-service.
     *
     * @param args les arguments de l'application, inutilisés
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
     * Interrompt chaque relais afin qu'un arrêt ne soit pas retenu par une synchronisation en
     * cours.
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