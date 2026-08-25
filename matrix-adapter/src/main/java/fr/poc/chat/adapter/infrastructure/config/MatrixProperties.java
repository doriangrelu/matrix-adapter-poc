package fr.poc.chat.adapter.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Où se trouve le homeserver, vu depuis l'adapter.
 *
 * @param baseUrl       l'URL de base de l'API Client-Server, par exemple {@code http://synapse:8008}
 * @param serverName    le nom du serveur Matrix, pour construire les identités pleinement qualifiées
 * @param syncTimeoutMs la durée pendant laquelle le homeserver peut garder une synchronisation ouverte
 */
@ConfigurationProperties(prefix = "matrix")
public record MatrixProperties(String baseUrl, String serverName, int syncTimeoutMs) {
}