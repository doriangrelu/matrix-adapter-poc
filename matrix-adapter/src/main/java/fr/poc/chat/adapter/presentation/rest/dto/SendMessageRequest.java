package fr.poc.chat.adapter.presentation.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corps de {@code POST /api/v1/rooms/{roomId}/messages}.
 *
 * <p>L'auteur n'en fait pas partie : il est lu dans l'en-tête {@code X-Chat-User}, de sorte que
 * l'identité et le contenu ne voyagent jamais au même endroit.
 *
 * @param body le texte en clair à publier
 */
public record SendMessageRequest(@NotBlank @Size(max = 2000) String body) {
}