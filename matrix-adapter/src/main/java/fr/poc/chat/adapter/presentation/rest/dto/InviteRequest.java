package fr.poc.chat.adapter.presentation.rest.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Body of {@code POST /api/v1/rooms/{roomId}/invitations}.
 *
 * @param user localpart of the chat user being invited
 */
public record InviteRequest(@NotBlank String user) {
}