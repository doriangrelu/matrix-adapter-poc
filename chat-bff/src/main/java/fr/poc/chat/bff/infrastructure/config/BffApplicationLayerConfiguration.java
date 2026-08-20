package fr.poc.chat.bff.infrastructure.config;

import fr.poc.chat.bff.application.service.RoomAccessService;
import fr.poc.chat.bff.application.usecase.BroadcastIncomingMessageUseCase;
import fr.poc.chat.bff.application.usecase.LoadConversationUseCase;
import fr.poc.chat.bff.application.usecase.SendChatMessageUseCase;
import fr.poc.chat.bff.domain.port.ChatBackendPort;
import fr.poc.chat.bff.domain.port.ChatPushPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires the application layer of the BFF; use cases stay plain Java objects.
 */
@Configuration
public class BffApplicationLayerConfiguration {

    @Bean
    public RoomAccessService roomAccessService(ChatBackendPort backend) {
        return new RoomAccessService(backend);
    }

    @Bean
    public LoadConversationUseCase loadConversationUseCase(ChatBackendPort backend,
                                                           RoomAccessService roomAccess,
                                                           ChatAdapterProperties properties) {
        return new LoadConversationUseCase(backend, roomAccess, properties.historySize());
    }

    @Bean
    public SendChatMessageUseCase sendChatMessageUseCase(ChatBackendPort backend, RoomAccessService roomAccess) {
        return new SendChatMessageUseCase(backend, roomAccess);
    }

    @Bean
    public BroadcastIncomingMessageUseCase broadcastIncomingMessageUseCase(ChatPushPort push) {
        return new BroadcastIncomingMessageUseCase(push);
    }
}
