package fr.poc.chat.bff.application.service;

import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.model.ChatRoom;
import fr.poc.chat.bff.domain.port.ChatBackendPort;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Application service: resolves once, then caches, the conversation the POC works on.
 *
 * <p>Both the "send" and the "load conversation" use cases need it; since a use case must not call
 * another use case, the shared behaviour lives here.
 *
 * <p>The cache is an {@link AtomicReference} because every HTTP and STOMP thread shares this
 * instance.
 */
public class RoomAccessService {

    private final ChatBackendPort backend;
    private final AtomicReference<ChatRoom> cachedRoom = new AtomicReference<>();

    /**
     * @param backend the chat backend able to name the conversation
     */
    public RoomAccessService(ChatBackendPort backend) {
        this.backend = backend;
    }

    /**
     * Returns the conversation, asking the backend on first use.
     *
     * @return the conversation
     * @throws ChatBackendUnavailableException if the backend is not ready, which also makes this
     *                                        a readiness check for the callers
     */
    public ChatRoom currentRoom() {
        ChatRoom known = cachedRoom.get();
        if (known != null) {
            return known;
        }
        cachedRoom.compareAndSet(null, backend.defaultRoom());
        return cachedRoom.get();
    }
}
