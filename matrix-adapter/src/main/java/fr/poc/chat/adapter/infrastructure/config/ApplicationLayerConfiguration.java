package fr.poc.chat.adapter.infrastructure.config;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.MessageProtectionService;
import fr.poc.chat.adapter.application.service.RoomMembershipService;
import fr.poc.chat.adapter.application.usecase.CreateRoomUseCase;
import fr.poc.chat.adapter.application.usecase.GetRoomHistoryUseCase;
import fr.poc.chat.adapter.application.usecase.InviteToRoomUseCase;
import fr.poc.chat.adapter.application.usecase.ListUserRoomsUseCase;
import fr.poc.chat.adapter.application.usecase.ProvisionChatUsersUseCase;
import fr.poc.chat.adapter.application.usecase.RelayUserEventsUseCase;
import fr.poc.chat.adapter.application.usecase.SendMessageUseCase;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;
import fr.poc.chat.adapter.domain.port.MessageCipherPort;
import fr.poc.chat.adapter.domain.port.SessionStorePort;
import fr.poc.chat.adapter.domain.port.SyncCursorStorePort;
import fr.poc.chat.adapter.domain.port.UserEventPublisherPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Assemble la couche applicative. Les use cases et les services applicatifs restent dépourvus de
 * toute annotation de framework : seule cette configuration connaît Spring.
 */
@Configuration
public class ApplicationLayerConfiguration {

    @Bean
    public MatrixSessionService matrixSessionService(MatrixGatewayPort matrixGateway,
                                                     SessionStorePort sessionStore,
                                                     ChatUserDirectoryPort userDirectory) {
        return new MatrixSessionService(matrixGateway, sessionStore, userDirectory);
    }

    @Bean
    public MessageProtectionService messageProtectionService(MessageCipherPort cipher) {
        return new MessageProtectionService(cipher);
    }

    @Bean
    public RoomMembershipService roomMembershipService(MatrixGatewayPort matrixGateway) {
        return new RoomMembershipService(matrixGateway);
    }

    @Bean
    public ListUserRoomsUseCase listUserRoomsUseCase(MatrixSessionService sessions,
                                                     RoomMembershipService memberships) {
        return new ListUserRoomsUseCase(sessions, memberships);
    }

    @Bean
    public CreateRoomUseCase createRoomUseCase(MatrixGatewayPort matrixGateway,
                                               MatrixSessionService sessions,
                                               ChatUserDirectoryPort userDirectory,
                                               MatrixProperties properties) {
        return new CreateRoomUseCase(matrixGateway, sessions, userDirectory, properties.serverName());
    }

    @Bean
    public InviteToRoomUseCase inviteToRoomUseCase(MatrixGatewayPort matrixGateway,
                                                   MatrixSessionService sessions,
                                                   RoomMembershipService memberships,
                                                   ChatUserDirectoryPort userDirectory,
                                                   MatrixProperties properties) {
        return new InviteToRoomUseCase(matrixGateway, sessions, memberships, userDirectory,
                properties.serverName());
    }

    @Bean
    public SendMessageUseCase sendMessageUseCase(MatrixGatewayPort matrixGateway,
                                                 MatrixSessionService sessions,
                                                 RoomMembershipService memberships,
                                                 MessageProtectionService protection) {
        return new SendMessageUseCase(matrixGateway, sessions, memberships, protection);
    }

    @Bean
    public GetRoomHistoryUseCase getRoomHistoryUseCase(MatrixGatewayPort matrixGateway,
                                                       MatrixSessionService sessions,
                                                       RoomMembershipService memberships,
                                                       MessageProtectionService protection) {
        return new GetRoomHistoryUseCase(matrixGateway, sessions, memberships, protection);
    }

    @Bean
    public ProvisionChatUsersUseCase provisionChatUsersUseCase(MatrixGatewayPort matrixGateway,
                                                               ChatUserDirectoryPort userDirectory) {
        return new ProvisionChatUsersUseCase(matrixGateway, userDirectory);
    }

    @Bean
    public RelayUserEventsUseCase relayUserEventsUseCase(MatrixGatewayPort matrixGateway,
                                                         MatrixSessionService sessions,
                                                         MessageProtectionService protection,
                                                         SyncCursorStorePort cursors,
                                                         UserEventPublisherPort publisher,
                                                         MatrixProperties properties) {
        return new RelayUserEventsUseCase(matrixGateway, sessions, protection, cursors, publisher,
                properties.syncTimeoutMs());
    }
}