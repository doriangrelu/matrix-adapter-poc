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
 * Adaptateur primaire : expose les use cases en HTTP.
 *
 * <p>L'appelant — le BFF — est authentifié par un secret de service partagé et indique, via
 * l'en-tête {@code X-Chat-User}, l'utilisateur du chat pour lequel il agit. Cet en-tête n'est
 * digne de confiance que parce que le jeton prouve que l'appelant est bien le BFF, lequel a
 * lui-même authentifié l'utilisateur final ; Matrix refuse de toute façon tout ce à quoi cet
 * utilisateur n'a pas droit.
 */
@RestController
@RequestMapping("/api/v1")
public class ChatController {

    /** En-tête désignant l'utilisateur du chat au nom duquel agit l'appelant. */
    public static final String CHAT_USER_HEADER = "X-Chat-User";

    private final ListUserRoomsUseCase listUserRooms;
    private final CreateRoomUseCase createRoom;
    private final InviteToRoomUseCase inviteToRoom;
    private final GetRoomHistoryUseCase getRoomHistory;
    private final SendMessageUseCase sendMessage;
    private final SseUserEventPublisher eventPublisher;
    private final long streamTimeoutMillis;

    /**
     * @param listUserRooms  liste les conversations d'un utilisateur
     * @param createRoom     crée une conversation
     * @param inviteToRoom   invite un utilisateur dans une conversation
     * @param getRoomHistory lit une conversation
     * @param sendMessage    publie un message
     * @param eventPublisher le flux Server-Sent Events consommé par le BFF
     * @param properties     porte le délai d'expiration du flux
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
     * {@code GET /api/v1/rooms} — les conversations que l'utilisateur a rejointes.
     *
     * @param chatUser l'utilisateur du chat pour lequel agit l'appelant
     * @return les salons, triés par nom
     */
    @GetMapping("/rooms")
    public List<RoomResponse> rooms(@RequestHeader(CHAT_USER_HEADER) String chatUser) {
        return listUserRooms.handle(chatUser).stream().map(RoomResponse::from).toList();
    }

    /**
     * {@code POST /api/v1/rooms} — crée une conversation et y invite ses premiers membres.
     *
     * @param chatUser l'utilisateur du chat qui crée le salon
     * @param request  le nom du salon et les utilisateurs à inviter
     * @return le salon créé
     */
    @PostMapping("/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse create(@RequestHeader(CHAT_USER_HEADER) String chatUser,
                               @Valid @RequestBody CreateRoomRequest request) {
        return RoomResponse.from(createRoom.handle(chatUser, request.name(), request.invitees()));
    }

    /**
     * {@code POST /api/v1/rooms/{roomId}/invitations} — invite un utilisateur dans une conversation.
     *
     * @param chatUser l'utilisateur du chat qui émet l'invitation
     * @param roomId   le salon dans lequel inviter
     * @param request  l'utilisateur invité
     */
    @PostMapping("/rooms/{roomId}/invitations")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void invite(@RequestHeader(CHAT_USER_HEADER) String chatUser,
                       @PathVariable String roomId,
                       @Valid @RequestBody InviteRequest request) {
        inviteToRoom.handle(chatUser, roomId, request.user());
    }

    /**
     * {@code GET /api/v1/rooms/{roomId}/messages} — l'historique déchiffré d'une conversation.
     *
     * @param chatUser l'utilisateur du chat pour lequel agit l'appelant
     * @param roomId   la conversation à lire
     * @param limit    le nombre maximum de messages, 50 par défaut
     * @return les messages en clair, du plus ancien au plus récent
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
     * {@code POST /api/v1/rooms/{roomId}/messages} — publie un message.
     *
     * <p>Répond {@code 202 Accepted} : Matrix a stocké le message, mais les abonnés l'apprennent
     * par le flux d'événements plutôt que par cette réponse.
     *
     * @param chatUser l'utilisateur du chat qui écrit le message
     * @param roomId   la conversation dans laquelle publier
     * @param request  le texte à publier
     * @return le message acquitté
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
     * {@code GET /api/v1/stream} — tous les messages que l'adapter relit depuis Matrix, pour tous
     * les utilisateurs, sous forme de Server-Sent Events.
     *
     * <p>C'est un flux de service à service : chaque événement nomme l'utilisateur dont la timeline
     * il provient, et c'est au BFF de le remettre au navigateur de cet utilisateur.
     *
     * @return le flux d'événements
     */
    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return eventPublisher.subscribe(streamTimeoutMillis);
    }
}