package fr.poc.chat.adapter.infrastructure.config;

import fr.poc.chat.adapter.domain.port.ChatEventPublisherPort;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;
import fr.poc.chat.adapter.domain.port.MessageCipherPort;
import fr.poc.chat.adapter.domain.port.SessionStorePort;
import fr.poc.chat.adapter.infrastructure.crypto.AesGcmMessageCipher;
import fr.poc.chat.adapter.infrastructure.directory.PropertiesChatUserDirectory;
import fr.poc.chat.adapter.infrastructure.matrix.SynapseHttpGateway;
import fr.poc.chat.adapter.infrastructure.messaging.StompChatEventPublisher;
import fr.poc.chat.adapter.infrastructure.store.InMemorySessionStore;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Binds the driven ports of the domain to their technical implementations.
 */
@Configuration
@EnableConfigurationProperties({MatrixProperties.class, AdapterProperties.class})
public class MatrixInfrastructureConfiguration {

    /** Long enough to hold a {@code /sync} long poll. */
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(70);

    @Bean
    public RestClient matrixRestClient(MatrixProperties properties) {
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory();
        requestFactory.setReadTimeout(READ_TIMEOUT);
        return RestClient.builder()
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .build();
    }

    @Bean
    public MatrixGatewayPort matrixGatewayPort(RestClient matrixRestClient) {
        return new SynapseHttpGateway(matrixRestClient);
    }

    @Bean
    public MessageCipherPort messageCipherPort(AdapterProperties properties) {
        return new AesGcmMessageCipher(properties.crypto().key());
    }

    @Bean
    public SessionStorePort sessionStorePort() {
        return new InMemorySessionStore();
    }

    @Bean
    public ChatUserDirectoryPort chatUserDirectoryPort(MatrixProperties properties) {
        return new PropertiesChatUserDirectory(properties);
    }

    @Bean
    public ChatEventPublisherPort chatEventPublisherPort(SimpMessagingTemplate messagingTemplate) {
        return new StompChatEventPublisher(messagingTemplate);
    }
}
