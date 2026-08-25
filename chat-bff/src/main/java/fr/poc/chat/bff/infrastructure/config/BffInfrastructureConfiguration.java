package fr.poc.chat.bff.infrastructure.config;

import fr.poc.chat.bff.domain.port.ChatBackendPort;
import fr.poc.chat.bff.domain.port.ChatPushPort;
import fr.poc.chat.bff.infrastructure.backend.ChatAdapterRestClient;
import fr.poc.chat.bff.infrastructure.push.SimpMessagingChatPush;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.client.RestClient;

/**
 * Binds the driven ports of the BFF to the adapter micro-service.
 */
@Configuration
@EnableConfigurationProperties(ChatAdapterProperties.class)
public class BffInfrastructureConfiguration {

    private static final String SERVICE_TOKEN_HEADER = "X-Service-Token";

    @Bean
    public RestClient adapterRestClient(ChatAdapterProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.baseUrl())
                .defaultHeader(SERVICE_TOKEN_HEADER, properties.serviceToken())
                .build();
    }

    @Bean
    public ChatBackendPort chatBackendPort(RestClient adapterRestClient) {
        return new ChatAdapterRestClient(adapterRestClient);
    }

    @Bean
    public ChatPushPort chatPushPort(SimpMessagingTemplate messagingTemplate) {
        return new SimpMessagingChatPush(messagingTemplate);
    }
}
