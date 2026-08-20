package fr.poc.chat.adapter.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Adapter specific settings: the shared secret protecting it from the outside world, and the key
 * used to encrypt message bodies before they reach the homeserver.
 *
 * @param serviceToken the secret every caller must present, on REST as well as on STOMP CONNECT
 * @param crypto       the message encryption settings
 */
@ConfigurationProperties(prefix = "adapter")
public record AdapterProperties(String serviceToken, Crypto crypto) {

    /**
     * Message encryption settings.
     *
     * <p>Rotating the key makes every already stored body unreadable: a real deployment would need
     * a key identifier in the wire format and a re-encryption plan.
     *
     * @param key the AES key, 32 bytes, base64 encoded
     */
    public record Crypto(String key) {
    }
}
