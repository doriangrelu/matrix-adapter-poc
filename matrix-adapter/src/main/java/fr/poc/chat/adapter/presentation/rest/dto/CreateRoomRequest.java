package fr.poc.chat.adapter.presentation.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body of {@code POST /api/v1/rooms}.
 *
 * @param name     display name of the conversation to create
 * @param invitees localparts of the chat users to invite, possibly empty
 */
public record CreateRoomRequest(@NotBlank @Size(max = 100) String name, List<String> invitees) {

    /**
     * Tolerates a missing invitee list, so that creating an empty room needs no payload noise.
     */
    public CreateRoomRequest {
        invitees = invitees == null ? List.of() : List.copyOf(invitees);
    }
}