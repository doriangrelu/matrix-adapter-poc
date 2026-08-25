package fr.poc.chat.adapter.infrastructure.matrix;

import com.fasterxml.jackson.databind.JsonNode;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.model.ChatRoom;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.MatrixUserId;
import fr.poc.chat.adapter.domain.model.RoomEvent;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.model.SyncResult;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Implémente le port Matrix au-dessus de l'API Client-Server v3 d'un homeserver Synapse.
 *
 * <p>Tout ce qui est propre à Matrix — points d'entrée, formes JSON, identifiants de transaction —
 * est confiné ici. Les corps de messages passent sans être touchés : ils sont déjà chiffrés
 * lorsqu'ils arrivent.
 */
public class MatrixHttpGateway implements MatrixGatewayPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(MatrixHttpGateway.class);
    private static final String CLIENT_API = "/_matrix/client/v3";
    private static final String TEXT_MESSAGE_TYPE = "m.room.message";

    private final RestClient restClient;

    /**
     * @param restClient le client pointant sur le homeserver, configuré avec un délai de lecture
     *                   assez long pour tenir un long-polling {@code /sync}
     */
    public MatrixHttpGateway(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public void registerIfAbsent(String localpart, String password) {
        Map<String, Object> payload = Map.of(
                "username", localpart,
                "password", password,
                "auth", Map.of("type", "m.login.dummy"),
                "inhibit_login", true);
        try {
            restClient.post()
                    .uri(CLIENT_API + "/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
            LOGGER.info("Registered matrix user {}", localpart);
        } catch (RestClientResponseException exception) {
            if (isErrorCode(exception, "M_USER_IN_USE")) {
                LOGGER.debug("Matrix user {} already exists", localpart);
                return;
            }
            throw new MatrixCommunicationException("Registration failed for " + localpart
                    + ": " + exception.getResponseBodyAsString(), exception);
        }
    }

    @Override
    public Optional<MatrixSession> login(String localpart, String password) {
        Map<String, Object> payload = Map.of(
                "type", "m.login.password",
                "identifier", Map.of("type", "m.id.user", "user", localpart),
                "password", password,
                "initial_device_display_name", "matrix-adapter");
        try {
            JsonNode response = restClient.post()
                    .uri(CLIENT_API + "/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(JsonNode.class);
            if (response == null || !response.hasNonNull("access_token")) {
                return Optional.empty();
            }
            return Optional.of(new MatrixSession(
                    new MatrixUserId(response.get("user_id").asText()),
                    response.get("access_token").asText(),
                    response.path("device_id").asText(null)));
        } catch (RestClientResponseException exception) {
            LOGGER.warn("Login failed for {}: HTTP {} {}", localpart,
                    exception.getStatusCode().value(), exception.getResponseBodyAsString());
            return Optional.empty();
        }
    }

    @Override
    public List<ChatRoom> listJoinedRooms(MatrixSession session) {
        try {
            JsonNode response = restClient.get()
                    .uri(CLIENT_API + "/joined_rooms")
                    .headers(headers -> authorize(headers, session))
                    .retrieve()
                    .body(JsonNode.class);
            List<ChatRoom> rooms = new ArrayList<>();
            for (JsonNode roomId : response == null ? emptyNode() : response.path("joined_rooms")) {
                RoomId id = new RoomId(roomId.asText());
                rooms.add(new ChatRoom(id, readRoomName(session, id)));
            }
            rooms.sort(Comparator.comparing(ChatRoom::name, String.CASE_INSENSITIVE_ORDER));
            return rooms;
        } catch (RestClientResponseException exception) {
            throw new MatrixCommunicationException("Unable to list the rooms: "
                    + exception.getResponseBodyAsString(), exception);
        }
    }

    @Override
    public ChatRoom createRoom(MatrixSession session, String name, List<String> invitees) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", name);
        payload.put("preset", "private_chat");
        payload.put("visibility", "private");
        payload.put("invite", invitees);
        try {
            JsonNode response = restClient.post()
                    .uri(CLIENT_API + "/createRoom")
                    .headers(headers -> authorize(headers, session))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(JsonNode.class);
            RoomId roomId = new RoomId(requireNode(response, "room_id").asText());
            LOGGER.info("Created room {} ({}) for {}", roomId.value(), name, session.userId().value());
            return new ChatRoom(roomId, name);
        } catch (RestClientResponseException exception) {
            throw new MatrixCommunicationException("Room creation failed: "
                    + exception.getResponseBodyAsString(), exception);
        }
    }

    @Override
    public void invite(MatrixSession session, RoomId roomId, String userId) {
        try {
            restClient.post()
                    .uri(CLIENT_API + "/rooms/{roomId}/invite", roomId.value())
                    .headers(headers -> authorize(headers, session))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("user_id", userId))
                    .retrieve()
                    .toBodilessEntity();
            LOGGER.info("Invited {} to {}", userId, roomId.value());
        } catch (RestClientResponseException exception) {
            throw new MatrixCommunicationException("Invitation failed for " + userId
                    + ": " + exception.getResponseBodyAsString(), exception);
        }
    }

    @Override
    public void join(MatrixSession session, RoomId roomId) {
        try {
            restClient.post()
                    .uri(CLIENT_API + "/join/{roomId}", roomId.value())
                    .headers(headers -> authorize(headers, session))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of())
                    .retrieve()
                    .toBodilessEntity();
            LOGGER.info("{} joined {}", session.userId().value(), roomId.value());
        } catch (RestClientResponseException exception) {
            throw new MatrixCommunicationException("Join failed for " + session.userId().value()
                    + ": " + exception.getResponseBodyAsString(), exception);
        }
    }

    @Override
    public String sendMessage(MatrixSession session, RoomId roomId, String protectedBody) {
        String transactionId = UUID.randomUUID().toString();
        Map<String, Object> payload = Map.of("msgtype", "m.text", "body", protectedBody);
        try {
            JsonNode response = restClient.put()
                    .uri(CLIENT_API + "/rooms/{roomId}/send/{type}/{txnId}",
                            roomId.value(), TEXT_MESSAGE_TYPE, transactionId)
                    .headers(headers -> authorize(headers, session))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(JsonNode.class);
            return requireNode(response, "event_id").asText();
        } catch (RestClientResponseException exception) {
            throw new MatrixCommunicationException("Message sending failed: "
                    + exception.getResponseBodyAsString(), exception);
        }
    }

    @Override
    public List<RoomEvent> fetchHistory(MatrixSession session, RoomId roomId, int limit) {
        try {
            JsonNode response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(CLIENT_API + "/rooms/{roomId}/messages")
                            .queryParam("dir", "b")
                            .queryParam("limit", limit)
                            .build(roomId.value()))
                    .headers(headers -> authorize(headers, session))
                    .retrieve()
                    .body(JsonNode.class);
            List<RoomEvent> events = new ArrayList<>();
            for (JsonNode event : response == null ? emptyNode() : response.path("chunk")) {
                toRoomEvent(event, roomId).ifPresent(events::add);
            }
            Collections.reverse(events);
            return events;
        } catch (RestClientResponseException exception) {
            throw new MatrixCommunicationException("History retrieval failed: "
                    + exception.getResponseBodyAsString(), exception);
        }
    }

    @Override
    public SyncResult sync(MatrixSession session, String since, int timeoutMillis) {
        try {
            JsonNode response = restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path(CLIENT_API + "/sync").queryParam("timeout", timeoutMillis);
                        if (since != null) {
                            uriBuilder.queryParam("since", since);
                        }
                        return uriBuilder.build();
                    })
                    .headers(headers -> authorize(headers, session))
                    .retrieve()
                    .body(JsonNode.class);
            if (response == null) {
                throw new MatrixCommunicationException("Empty sync response");
            }
            return new SyncResult(response.path("next_batch").asText(null),
                    extractTimelineEvents(response),
                    extractInvitations(response));
        } catch (RestClientResponseException exception) {
            throw new MatrixCommunicationException("Sync failed: "
                    + exception.getResponseBodyAsString(), exception);
        }
    }

    /**
     * Lit le nom affiché depuis l'état du salon, en retombant sur son identifiant pour les salons
     * sans nom.
     */
    private String readRoomName(MatrixSession session, RoomId roomId) {
        try {
            JsonNode state = restClient.get()
                    .uri(CLIENT_API + "/rooms/{roomId}/state/m.room.name", roomId.value())
                    .headers(headers -> authorize(headers, session))
                    .retrieve()
                    .body(JsonNode.class);
            return state == null ? null : state.path("name").asText(null);
        } catch (RestClientResponseException exception) {
            // Un salon sans nom est un cas normal, pas un échec.
            return null;
        }
    }

    private List<RoomEvent> extractTimelineEvents(JsonNode syncResponse) {
        List<RoomEvent> events = new ArrayList<>();
        Iterator<Map.Entry<String, JsonNode>> rooms = syncResponse.path("rooms").path("join").fields();
        while (rooms.hasNext()) {
            Map.Entry<String, JsonNode> room = rooms.next();
            RoomId roomId = new RoomId(room.getKey());
            for (JsonNode event : room.getValue().path("timeline").path("events")) {
                toRoomEvent(event, roomId).ifPresent(events::add);
            }
        }
        return events;
    }

    private List<RoomId> extractInvitations(JsonNode syncResponse) {
        List<RoomId> invitations = new ArrayList<>();
        Iterator<String> rooms = syncResponse.path("rooms").path("invite").fieldNames();
        while (rooms.hasNext()) {
            invitations.add(new RoomId(rooms.next()));
        }
        return invitations;
    }

    private Optional<RoomEvent> toRoomEvent(JsonNode event, RoomId roomId) {
        if (!TEXT_MESSAGE_TYPE.equals(event.path("type").asText())) {
            return Optional.empty();
        }
        JsonNode content = event.path("content");
        if (!content.hasNonNull("body")) {
            return Optional.empty();
        }
        return Optional.of(new RoomEvent(
                event.path("event_id").asText(),
                roomId,
                new MatrixUserId(event.path("sender").asText()),
                content.get("body").asText(),
                Instant.ofEpochMilli(event.path("origin_server_ts").asLong(System.currentTimeMillis()))));
    }

    private void authorize(HttpHeaders headers, MatrixSession session) {
        headers.setBearerAuth(session.accessToken());
    }

    private JsonNode emptyNode() {
        return com.fasterxml.jackson.databind.node.MissingNode.getInstance();
    }

    private JsonNode requireNode(JsonNode parent, String field) {
        if (parent == null || !parent.hasNonNull(field)) {
            throw new MatrixCommunicationException("Missing '" + field + "' in the homeserver response");
        }
        return parent.get(field);
    }

    private boolean isErrorCode(RestClientResponseException exception, String errorCode) {
        return exception.getResponseBodyAsString().contains("\"" + errorCode + "\"");
    }
}