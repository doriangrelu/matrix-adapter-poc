package fr.poc.chat.adapter.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Where the homeserver lives, seen from the adapter.
 *
 * @param baseUrl       base URL of the Client-Server API, e.g. {@code http://synapse:8008}
 * @param serverName    the Matrix server name, used to build fully qualified user identities
 * @param syncTimeoutMs how long the homeserver may hold a sync request open
 */
@ConfigurationProperties(prefix = "matrix")
public record MatrixProperties(String baseUrl, String serverName, int syncTimeoutMs) {
}
