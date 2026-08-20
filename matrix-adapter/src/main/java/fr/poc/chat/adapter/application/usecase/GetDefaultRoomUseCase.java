package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.RoomDirectoryService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.model.RoomId;

/**
 * Exposes the room backing the POC conversation to the callers of the adapter.
 *
 * <p>Callers use it as a readiness probe as much as a lookup: as long as the homeserver has not
 * been provisioned, it fails, which is how the BFF knows the chat is not up yet.
 */
public class GetDefaultRoomUseCase {

    private final RoomDirectoryService rooms;

    /**
     * @param rooms resolves the conversation
     */
    public GetDefaultRoomUseCase(RoomDirectoryService rooms) {
        this.rooms = rooms;
    }

    /**
     * @return the room backing the conversation
     * @throws MatrixCommunicationException if it has not been provisioned yet
     */
    public RoomId handle() {
        return rooms.defaultRoom();
    }
}
