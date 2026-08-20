package fr.poc.chat.adapter.infrastructure.config;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.MessageProtectionService;
import fr.poc.chat.adapter.application.service.RoomDirectoryService;
import fr.poc.chat.adapter.application.usecase.GetDefaultRoomUseCase;
import fr.poc.chat.adapter.application.usecase.GetRoomHistoryUseCase;
import fr.poc.chat.adapter.application.usecase.ProvisionChatSpaceUseCase;
import fr.poc.chat.adapter.application.usecase.RelayRoomEventsUseCase;
import fr.poc.chat.adapter.application.usecase.SendMessageUseCase;
import fr.poc.chat.adapter.domain.port.ChatEventPublisherPort;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;
import fr.poc.chat.adapter.domain.port.MessageCipherPort;
import fr.poc.chat.adapter.domain.port.SessionStorePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires the application layer. Use cases and application services stay free of any framework
 * annotation: only this configuration knows about Spring.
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
    public RoomDirectoryService roomDirectoryService(MatrixGatewayPort matrixGateway, MatrixProperties properties) {
        return new RoomDirectoryService(matrixGateway, properties.fullRoomAlias());
    }

    @Bean
    public SendMessageUseCase sendMessageUseCase(MatrixGatewayPort matrixGateway,
                                                 MatrixSessionService sessions,
                                                 RoomDirectoryService rooms,
                                                 MessageProtectionService protection) {
        return new SendMessageUseCase(matrixGateway, sessions, rooms, protection);
    }

    @Bean
    public GetRoomHistoryUseCase getRoomHistoryUseCase(MatrixGatewayPort matrixGateway,
                                                       MatrixSessionService sessions,
                                                       RoomDirectoryService rooms,
                                                       MessageProtectionService protection) {
        return new GetRoomHistoryUseCase(matrixGateway, sessions, rooms, protection);
    }

    @Bean
    public GetDefaultRoomUseCase getDefaultRoomUseCase(RoomDirectoryService rooms) {
        return new GetDefaultRoomUseCase(rooms);
    }

    @Bean
    public ProvisionChatSpaceUseCase provisionChatSpaceUseCase(MatrixGatewayPort matrixGateway,
                                                               ChatUserDirectoryPort userDirectory,
                                                               MatrixSessionService sessions,
                                                               RoomDirectoryService rooms,
                                                               MatrixProperties properties) {
        return new ProvisionChatSpaceUseCase(matrixGateway,
                userDirectory,
                sessions,
                rooms,
                properties.room().aliasLocalpart(),
                properties.room().displayName(),
                properties.relayUser());
    }

    @Bean
    public RelayRoomEventsUseCase relayRoomEventsUseCase(MatrixGatewayPort matrixGateway,
                                                         MatrixSessionService sessions,
                                                         RoomDirectoryService rooms,
                                                         MessageProtectionService protection,
                                                         ChatEventPublisherPort publisher,
                                                         MatrixProperties properties) {
        return new RelayRoomEventsUseCase(matrixGateway,
                sessions,
                rooms,
                protection,
                publisher,
                properties.relayUser(),
                properties.syncTimeoutMs());
    }
}
