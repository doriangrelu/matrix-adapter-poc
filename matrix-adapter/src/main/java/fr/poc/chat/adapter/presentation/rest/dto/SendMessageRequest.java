package fr.poc.chat.adapter.presentation.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body of {@code POST /api/v1/messages}.
 *
 * <p>The author is not part of it: it is read from the {@code X-Chat-User} header, so that
 * identity and content never travel in the same place.
 *
 * @param body the clear text to publish
 */
public record SendMessageRequest(@NotBlank @Size(max = 2000) String body) {
}
