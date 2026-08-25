package fr.poc.chat.bff.infrastructure.backend;

import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.model.ChatRoomView;
import fr.poc.chat.bff.domain.port.ChatBackendPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

/**
 * Implements the chat port by calling the adapter micro-service over HTTP.
 */
public class ChatAdapterRestClient implements ChatBackendPort {

    private static final String CHAT_USER_HEADER = "X-Chat-User";

    private final RestClient restClient;

    /**
     * @param restClient client pointing at the adapter, already carrying the service token
     */
    public ChatAdapterRestClient(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public List<ChatRoomView> rooms(String chatUser) {
        try {
            List<AdapterRoomPayload> payloads = restClient.get()
                    .uri("/api/v1/rooms")
                    .header(CHAT_USER_HEADER, chatUser)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<AdapterRoomPayload>>() {
                    });
            return payloads == null ? List.of() : payloads.stream().map(AdapterRoomPayload::toDomain).toList();
        } catch (RestClientException exception) {
            throw new ChatBackendUnavailableException("Unable to list the conversations", exception);
        }
    }

    @Override
    public ChatRoomView createRoom(String chatUser, String name, List<String> invitees) {
        try {
            AdapterRoomPayload payload = restClient.post()
                    .uri("/api/v1/rooms")
                    .header(CHAT_USER_HEADER, chatUser)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("name", name, "invitees", invitees))
                    .retrieve()
                    .body(AdapterRoomPayload.class);
            if (payload == null) {
                throw new ChatBackendUnavailableException("The adapter did not return the created room");
            }
            return payload.toDomain();
        } catch (RestClientException exception) {
            throw new ChatBackendUnavailableException("Unable to create the conversation", exception);
        }
    }

    @Override
    public void invite(String chatUser, String roomId, String invitee) {
        try {
            restClient.post()
                    .uri("/api/v1/rooms/{roomId}/invitations", roomId)
                    .header(CHAT_USER_HEADER, chatUser)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("user", invitee))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new ChatBackendUnavailableException("Unable to invite " + invitee, exception);
        }
    }

    @Override
    public List<ChatMessageView> history(String chatUser, String roomId, int limit) {
        try {
            List<AdapterMessagePayload> payloads = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/rooms/{roomId}/messages")
                            .queryParam("limit", limit)
                            .build(roomId))
                    .header(CHAT_USER_HEADER, chatUser)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<AdapterMessagePayload>>() {
                    });
            return payloads == null ? List.of() : payloads.stream().map(AdapterMessagePayload::toDomain).toList();
        } catch (RestClientException exception) {
            throw new ChatBackendUnavailableException("Unable to load the conversation history", exception);
        }
    }

    @Override
    public ChatMessageView send(String chatUser, String roomId, String body) {
        try {
            AdapterMessagePayload payload = restClient.post()
                    .uri("/api/v1/rooms/{roomId}/messages", roomId)
                    .header(CHAT_USER_HEADER, chatUser)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("body", body))
                    .retrieve()
                    .body(AdapterMessagePayload.class);
            if (payload == null) {
                throw new ChatBackendUnavailableException("The adapter did not acknowledge the message");
            }
            return payload.toDomain();
        } catch (RestClientException exception) {
            throw new ChatBackendUnavailableException("Unable to send the message", exception);
        }
    }
}
