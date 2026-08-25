package fr.poc.chat.adapter.infrastructure.config;

import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;
import fr.poc.chat.adapter.domain.port.MessageCipherPort;
import fr.poc.chat.adapter.infrastructure.crypto.AesGcmMessageCipher;
import fr.poc.chat.adapter.infrastructure.matrix.MatrixHttpGateway;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Binds the driven ports of the domain to their technical implementations.
 *
 * <p>The persistence adapters are Spring Data repositories, discovered by component scanning; only
 * the Matrix gateway and the cipher need assembling here.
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
        return new MatrixHttpGateway(matrixRestClient);
    }

    @Bean
    public MessageCipherPort messageCipherPort(AdapterProperties properties) {
        return new AesGcmMessageCipher(properties.crypto().key());
    }
}
