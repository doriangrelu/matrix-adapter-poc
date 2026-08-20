package fr.poc.chat.bff.infrastructure.config;

import fr.poc.chat.bff.domain.port.ChatBackendPort;
import fr.poc.chat.bff.domain.port.ChatPushPort;
import fr.poc.chat.bff.infrastructure.backend.ChatAdapterRestClient;
import fr.poc.chat.bff.infrastructure.push.SimpMessagingChatPush;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestClient;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

/**
 * Binds the driven ports of the BFF to the adapter micro-service.
 */
@Configuration
@EnableScheduling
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

    @Bean
    public WebSocketStompClient adapterStompClient() {
        WebSocketStompClient client = new WebSocketStompClient(new StandardWebSocketClient());
        client.setMessageConverter(new MappingJackson2MessageConverter());
        return client;
    }
}
