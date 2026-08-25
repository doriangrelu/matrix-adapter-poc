package fr.poc.chat.adapter.presentation.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Corps de {@code POST /api/v1/rooms}.
 *
 * @param name     le nom affiché de la conversation à créer
 * @param invitees les parties locales des utilisateurs du chat à inviter, éventuellement aucune
 */
public record CreateRoomRequest(@NotBlank @Size(max = 100) String name, List<String> invitees) {

    /**
     * Tolère une liste d'invités absente, pour que créer un salon vide ne demande aucun champ
     * superflu.
     */
    public CreateRoomRequest {
        invitees = invitees == null ? List.of() : List.copyOf(invitees);
    }
}