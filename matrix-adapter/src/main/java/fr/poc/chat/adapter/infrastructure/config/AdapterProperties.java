package fr.poc.chat.adapter.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Réglages propres à l'adapter : le secret partagé qui le protège de l'extérieur, la clé utilisée
 * pour chiffrer les corps de messages, et la durée de vie du flux d'événements sortant.
 *
 * @param serviceToken    le secret que tout appelant doit présenter, sur l'API comme sur le flux
 * @param streamTimeoutMs la durée pendant laquelle un flux reste ouvert avant que le consommateur
 *                        doive se reconnecter
 * @param crypto          les réglages de chiffrement des messages
 */
@ConfigurationProperties(prefix = "adapter")
public record AdapterProperties(String serviceToken, long streamTimeoutMs, Crypto crypto) {

    /**
     * Réglages de chiffrement des messages.
     *
     * <p>Changer la clé rend illisible tout corps déjà stocké : un déploiement réel aurait besoin
     * d'un identifiant de clé dans le format de transport et d'un plan de re-chiffrement.
     *
     * @param key la clé AES, 32 octets, encodée en base64
     */
    public record Crypto(String key) {
    }
}