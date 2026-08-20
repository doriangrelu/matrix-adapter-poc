package fr.poc.chat.adapter.presentation.rest;

import fr.poc.chat.adapter.application.usecase.GetDefaultRoomUseCase;
import fr.poc.chat.adapter.application.usecase.GetRoomHistoryUseCase;
import fr.poc.chat.adapter.application.usecase.SendMessageCommand;
import fr.poc.chat.adapter.application.usecase.SendMessageUseCase;
import fr.poc.chat.adapter.presentation.rest.dto.ChatMessageResponse;
import fr.poc.chat.adapter.presentation.rest.dto.RoomResponse;
import fr.poc.chat.adapter.presentation.rest.dto.SendMessageRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Driving adapter: exposes the use cases over HTTP.
 *
 * <p>The caller — the BFF — is authenticated by a shared service token and states which chat user
 * it acts for through the {@code X-Chat-User} header. That header is trusted only because the
 * token proves the caller is the BFF, which itself authenticated the end user; the user directory
 * still refuses any identity it does not know.
 *
 * <p>This class contains no logic of its own: it maps HTTP onto use cases and back.
 */
@RestController
@RequestMapping("/api/v1")
public class ChatController {

    /** Header naming the chat user the caller acts on behalf of. */
    public static final String CHAT_USER_HEADER = "X-Chat-User";

    private final SendMessageUseCase sendMessage;
    private final GetRoomHistoryUseCase getRoomHistory;
    private final GetDefaultRoomUseCase getDefaultRoom;

    /**
     * @param sendMessage    publishes a message
     * @param getRoomHistory reads the conversation
     * @param getDefaultRoom names the conversation
     */
    public ChatController(SendMessageUseCase sendMessage,
                          GetRoomHistoryUseCase getRoomHistory,
                          GetDefaultRoomUseCase getDefaultRoom) {
        this.sendMessage = sendMessage;
        this.getRoomHistory = getRoomHistory;
        this.getDefaultRoom = getDefaultRoom;
    }

    /**
     * {@code GET /api/v1/rooms/default} — names the conversation, and doubles as a readiness
     * check: it fails as long as the homeserver has not been provisioned.
     *
     * @return the conversation identifier
     */
    @GetMapping("/rooms/default")
    public RoomResponse defaultRoom() {
        return new RoomResponse(getDefaultRoom.handle().value());
    }

    /**
     * {@code GET /api/v1/messages} — returns the deciphered history.
     *
     * @param chatUser the chat user the caller acts for
     * @param limit    the maximum number of messages, 50 by default
     * @return the messages in clear text, oldest first
     */
    @GetMapping("/messages")
    public List<ChatMessageResponse> history(@RequestHeader(CHAT_USER_HEADER) String chatUser,
                                             @RequestParam(defaultValue = "50") int limit) {
        return getRoomHistory.handle(chatUser, limit).stream()
                .map(ChatMessageResponse::from)
                .toList();
    }

    /**
     * {@code POST /api/v1/messages} — publishes a message, encrypted on its way to the homeserver.
     *
     * <p>Answers {@code 202 Accepted}: the message is stored, but subscribers learn about it
     * through the relay rather than through this response.
     *
     * @param chatUser the chat user authoring the message
     * @param request  the text to publish
     * @return the acknowledged message
     */
    @PostMapping("/messages")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ChatMessageResponse send(@RequestHeader(CHAT_USER_HEADER) String chatUser,
                                    @Valid @RequestBody SendMessageRequest request) {
        return ChatMessageResponse.from(sendMessage.handle(new SendMessageCommand(chatUser, request.body())));
    }
}
