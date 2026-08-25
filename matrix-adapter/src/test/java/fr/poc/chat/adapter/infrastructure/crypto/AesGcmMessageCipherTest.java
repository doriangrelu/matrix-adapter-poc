package fr.poc.chat.adapter.infrastructure.crypto;

import fr.poc.chat.adapter.domain.port.MessageCipherPort;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Vérifie que le chiffrement côté serveur tient ses promesses : aller-retour fidèle, chiffrés
 * distincts pour un même texte, et refus d'un contenu altéré.
 */
class AesGcmMessageCipherTest {

    private static final String KEY = "cG9jLW1hdHJpeC1hZGFwdGVyLWRlbW8ta2V5LTMyISE=";

    private final MessageCipherPort cipher = new AesGcmMessageCipher(KEY);

    @Test
    void should_round_trip_a_message() {
        String cipherText = cipher.encrypt("Bonjour Bob, à bientôt !");

        assertThat(cipherText).startsWith("enc:v1:").doesNotContain("Bonjour");
        assertThat(cipher.isEncrypted(cipherText)).isTrue();
        assertThat(cipher.decrypt(cipherText)).isEqualTo("Bonjour Bob, à bientôt !");
    }

    @Test
    void should_produce_a_different_cipher_text_for_the_same_input() {
        assertThat(cipher.encrypt("idem")).isNotEqualTo(cipher.encrypt("idem"));
    }

    @Test
    void should_not_recognise_a_clear_text_body() {
        assertThat(cipher.isEncrypted("just a plain body")).isFalse();
    }

    @Test
    void should_reject_a_tampered_cipher_text() {
        String cipherText = cipher.encrypt("message intact");
        String tampered = cipherText.substring(0, cipherText.length() - 4) + "AAA=";

        assertThatThrownBy(() -> cipher.decrypt(tampered))
                .hasMessageContaining("Unable to decrypt");
    }

    @Test
    void should_reject_a_key_of_the_wrong_size() {
        assertThatThrownBy(() -> new AesGcmMessageCipher("c2hvcnQta2V5"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}