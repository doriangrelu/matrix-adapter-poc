package fr.poc.chat.adapter.presentation.rest;

import fr.poc.chat.adapter.application.usecase.CreateRoomUseCase;
import fr.poc.chat.adapter.application.usecase.GetRoomHistoryUseCase;
import fr.poc.chat.adapter.application.usecase.InviteToRoomUseCase;
import fr.poc.chat.adapter.application.usecase.ListUserRoomsUseCase;
import fr.poc.chat.adapter.application.usecase.SendMessageCommand;
import fr.poc.chat.adapter.application.usecase.SendMessageUseCase;
import fr.poc.chat.adapter.infrastructure.config.AdapterProperties;
import fr.poc.chat.adapter.infrastructure.stream.SseUserEventPublisher;
import fr.poc.chat.adapter.presentation.rest.dto.ChatMessageResponse;
import fr.poc.chat.adapter.presentation.rest.dto.CreateRoomRequest;
import fr.poc.chat.adapter.presentation.rest.dto.InviteRequest;
import fr.poc.chat.adapter.presentation.rest.dto.RoomResponse;
import fr.poc.chat.adapter.presentation.rest.dto.SendMessageRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * Driving adapter: exposes the use cases over HTTP.
 *
 * <p>The caller — the BFF — is authenticated by a shared service token and states which chat user
 * it acts for through the {@code X-Chat-User} header. That header is trusted only because the
 * token proves the caller is the BFF, which itself authenticated the end user; Matrix still
 * refuses anything that user is not entitled to.
 */
@RestController
@RequestMapping("/api/v1")
public class ChatController {

    /** Header naming the chat user the caller acts on behalf of. */
    public static final String CHAT_USER_HEADER = "X-Chat-User";

    private final ListUserRoomsUseCase listUserRooms;
    private final CreateRoomUseCase createRoom;
    private final InviteToRoomUseCase inviteToRoom;
    private final GetRoomHistoryUseCase getRoomHistory;
    private final SendMessageUseCase sendMessage;
    private final SseUserEventPublisher eventPublisher;
    private final long streamTimeoutMillis;

    /**
     * @param listUserRooms  lists the conversations of a user
     * @param createRoom     creates an encrypted conversation
     * @param inviteToRoom   invites a user into a conversation
     * @param getRoomHistory reads one conversation
     * @param sendMessage    publishes a message
     * @param eventPublisher the Server-Sent Events stream consumed by the BFF
     * @param properties     holds the stream timeout
     */
    public ChatController(ListUserRoomsUseCase listUserRooms,
                          CreateRoomUseCase createRoom,
                          InviteToRoomUseCase inviteToRoom,
                          GetRoomHistoryUseCase getRoomHistory,
                          SendMessageUseCase sendMessage,
                          SseUserEventPublisher eventPublisher,
                          AdapterProperties properties) {
        this.listUserRooms = listUserRooms;
        this.createRoom = createRoom;
        this.inviteToRoom = inviteToRoom;
        this.getRoomHistory = getRoomHistory;
        this.sendMessage = sendMessage;
        this.eventPublisher = eventPublisher;
        this.streamTimeoutMillis = properties.streamTimeoutMs();
    }

    /**
     * {@code GET /api/v1/rooms} — the conversations the user has joined.
     *
     * @param chatUser the chat user the caller acts for
     * @return the rooms, ordered by name
     */
    @GetMapping("/rooms")
    public List<RoomResponse> rooms(@RequestHeader(CHAT_USER_HEADER) String chatUser) {
        return listUserRooms.handle(chatUser).stream().map(RoomResponse::from).toList();
    }

    /**
     * {@code POST /api/v1/rooms} — creates an encrypted conversation and invites its first members.
     *
     * @param chatUser the chat user creating the room
     * @param request  the room name and the users to invite
     * @return the created room
     */
    @PostMapping("/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse create(@RequestHeader(CHAT_USER_HEADER) String chatUser,
                               @Valid @RequestBody CreateRoomRequest request) {
        return RoomResponse.from(createRoom.handle(chatUser, request.name(), request.invitees()));
    }

    /**
     * {@code POST /api/v1/rooms/{roomId}/invitations} — invites a user into a conversation.
     *
     * @param chatUser the chat user issuing the invitation
     * @param roomId   the room to invite into
     * @param request  the user being invited
     */
    @PostMapping("/rooms/{roomId}/invitations")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void invite(@RequestHeader(CHAT_USER_HEADER) String chatUser,
                       @PathVariable String roomId,
                       @Valid @RequestBody InviteRequest request) {
        inviteToRoom.handle(chatUser, roomId, request.user());
    }

    /**
     * {@code GET /api/v1/rooms/{roomId}/messages} — the deciphered history of one conversation.
     *
     * @param chatUser the chat user the caller acts for
     * @param roomId   the conversation to read
     * @param limit    the maximum number of messages, 50 by default
     * @return the messages in clear text, oldest first
     */
    @GetMapping("/rooms/{roomId}/messages")
    public List<ChatMessageResponse> history(@RequestHeader(CHAT_USER_HEADER) String chatUser,
                                             @PathVariable String roomId,
                                             @RequestParam(defaultValue = "50") int limit) {
        return getRoomHistory.handle(chatUser, roomId, limit).stream()
                .map(ChatMessageResponse::from)
                .toList();
    }

    /**
     * {@code POST /api/v1/rooms/{roomId}/messages} — publishes a message.
     *
     * <p>Answers {@code 202 Accepted}: Matrix has stored the message, but subscribers learn about
     * it through the event stream rather than through this response.
     *
     * @param chatUser the chat user authoring the message
     * @param roomId   the conversation to publish in
     * @param request  the text to publish
     * @return the acknowledged message
     */
    @PostMapping("/rooms/{roomId}/messages")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ChatMessageResponse send(@RequestHeader(CHAT_USER_HEADER) String chatUser,
                                    @PathVariable String roomId,
                                    @Valid @RequestBody SendMessageRequest request) {
        return ChatMessageResponse.from(
                sendMessage.handle(new SendMessageCommand(chatUser, roomId, request.body())));
    }

    /**
     * {@code GET /api/v1/stream} — every message the adapter reads back from Matrix, for every
     * user, as Server-Sent Events.
     *
     * <p>This is a service-to-service stream: each event names the user whose timeline it came out
     * of, and it is the BFF's job to hand it to that user's browser.
     *
     * @return the event stream
     */
    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return eventPublisher.subscribe(streamTimeoutMillis);
    }
}
