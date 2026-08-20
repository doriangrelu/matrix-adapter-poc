package fr.poc.chat.bff.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Coordinates of the adapter micro-service.
 *
 * @param baseUrl      base URL of its REST API, e.g. {@code http://matrix-adapter:8081}
 * @param websocketUrl URL of its STOMP endpoint, e.g. {@code ws://matrix-adapter:8081/ws}
 * @param serviceToken the shared secret presented on both channels
 * @param historySize  how many past messages the chat page displays
 */
@ConfigurationProperties(prefix = "chat.adapter")
public record ChatAdapterProperties(String baseUrl,
                                    String websocketUrl,
                                    String serviceToken,
                                    int historySize) {
}
