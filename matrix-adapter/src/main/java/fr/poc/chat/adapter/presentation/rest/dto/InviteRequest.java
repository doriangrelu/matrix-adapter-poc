package fr.poc.chat.adapter.presentation.rest.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Corps de {@code POST /api/v1/rooms/{roomId}/invitations}.
 *
 * @param user la partie locale de l'utilisateur du chat invité
 */
public record InviteRequest(@NotBlank String user) {
}