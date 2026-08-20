package fr.poc.chat.bff.domain.model;

/**
 * The conversation the POC is about, as identified by the chat backend.
 *
 * <p>The BFF only ever displays it: resolving and provisioning are the adapter's business.
 *
 * @param id the opaque identifier returned by the backend
 */
public record ChatRoom(String id) {

    /**
     * @throws IllegalArgumentException if the identifier is blank
     */
    public ChatRoom {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("A room requires an id");
        }
    }
}
