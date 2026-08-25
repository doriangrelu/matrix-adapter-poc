package fr.poc.chat.bff.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Coordonnées du micro-service adapter.
 *
 * <p>Une seule URL : l'API REST et le flux d'événements sont tous deux du HTTP simple sur le même
 * hôte, ce qui est précisément ce qu'a apporté la suppression de la seconde pile de messagerie.
 *
 * @param baseUrl      l'URL de base de l'adapter, par exemple {@code http://matrix-adapter:8081}
 * @param serviceToken le secret partagé présenté sur l'API comme sur le flux
 * @param historySize  le nombre de messages passés qu'affiche la page de chat
 */
@ConfigurationProperties(prefix = "chat.adapter")
public record ChatAdapterProperties(String baseUrl, String serviceToken, int historySize) {
}