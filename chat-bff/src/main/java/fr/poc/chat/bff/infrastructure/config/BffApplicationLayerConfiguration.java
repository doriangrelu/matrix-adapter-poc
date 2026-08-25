package fr.poc.chat.bff.infrastructure.config;

import fr.poc.chat.bff.application.service.UserRoomsService;
import fr.poc.chat.bff.application.usecase.DeliverIncomingMessageUseCase;
import fr.poc.chat.bff.application.usecase.LoadWorkspaceUseCase;
import fr.poc.chat.bff.application.usecase.OpenConversationUseCase;
import fr.poc.chat.bff.application.usecase.SendChatMessageUseCase;
import fr.poc.chat.bff.domain.port.ChatBackendPort;
import fr.poc.chat.bff.domain.port.ChatPushPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Assemble la couche applicative du BFF ; les use cases restent de simples objets Java.
 */
@Configuration
public class BffApplicationLayerConfiguration {

    @Bean
    public UserRoomsService userRoomsService(ChatBackendPort backend) {
        return new UserRoomsService(backend);
    }

    @Bean
    public LoadWorkspaceUseCase loadWorkspaceUseCase(ChatBackendPort backend,
                                                     UserRoomsService userRooms,
                                                     ChatAdapterProperties properties) {
        return new LoadWorkspaceUseCase(backend, userRooms, properties.historySize());
    }

    @Bean
    public SendChatMessageUseCase sendChatMessageUseCase(ChatBackendPort backend, UserRoomsService userRooms) {
        return new SendChatMessageUseCase(backend, userRooms);
    }

    @Bean
    public OpenConversationUseCase openConversationUseCase(ChatBackendPort backend, UserRoomsService userRooms) {
        return new OpenConversationUseCase(backend, userRooms);
    }

    @Bean
    public DeliverIncomingMessageUseCase deliverIncomingMessageUseCase(ChatPushPort push) {
        return new DeliverIncomingMessageUseCase(push);
    }
}