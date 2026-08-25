package fr.poc.chat.adapter.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Adapter specific settings: the shared secret protecting it from the outside world, the key used
 * to encrypt message bodies, and the lifetime of the outbound event stream.
 *
 * @param serviceToken    the secret every caller must present on the API and on the event stream
 * @param streamTimeoutMs how long an event stream stays open before the consumer must reconnect
 * @param crypto          the message encryption settings
 */
@ConfigurationProperties(prefix = "adapter")
public record AdapterProperties(String serviceToken, long streamTimeoutMs, Crypto crypto) {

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
