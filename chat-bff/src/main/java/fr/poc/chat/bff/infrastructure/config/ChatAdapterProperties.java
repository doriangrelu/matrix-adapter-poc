package fr.poc.chat.bff.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Coordinates of the adapter micro-service.
 *
 * <p>One URL only: the REST API and the event stream are both plain HTTP on the same host, which
 * is what removing the second messaging stack bought.
 *
 * @param baseUrl      base URL of the adapter, e.g. {@code http://matrix-adapter:8081}
 * @param serviceToken the shared secret presented on the API and on the stream
 * @param historySize  how many past messages the chat page displays
 */
@ConfigurationProperties(prefix = "chat.adapter")
public record ChatAdapterProperties(String baseUrl, String serviceToken, int historySize) {
}
