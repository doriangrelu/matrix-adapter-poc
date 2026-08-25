package fr.poc.chat.adapter.infrastructure.crypto;

import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.port.MessageCipherPort;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Server side encryption of message bodies: AES-256-GCM with a key owned by the adapter.
 *
 * <p>The homeserver therefore only ever stores ciphertext, while clients keep receiving clear text:
 * this is deliberately <em>not</em> end-to-end encryption.
 *
 * <p>GCM is an authenticated mode, so a body tampered with in the homeserver's database fails to
 * decrypt rather than coming back altered. A fresh random IV per message means the same text never
 * produces the same ciphertext twice.
 *
 * <p>Wire format: {@code enc:v1:base64(iv ‖ ciphertext ‖ tag)}.
 */
public class AesGcmMessageCipher implements MessageCipherPort {

    private static final String PREFIX = "enc:v1:";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;

    private final SecretKey key;
    private final SecureRandom random = new SecureRandom();

    /**
     * @param base64Key the AES key, 32 bytes, base64 encoded
     * @throws IllegalArgumentException if the key is not valid base64 or not 32 bytes long, so
     *                                  that a misconfigured key fails at startup rather than on
     *                                  the first message
     */
    public AesGcmMessageCipher(String base64Key) {
        byte[] rawKey = Base64.getDecoder().decode(base64Key);
        if (rawKey.length != 32) {
            throw new IllegalArgumentException("A 256 bits (32 bytes) base64 key is required, got " + rawKey.length);
        }
        this.key = new SecretKeySpec(rawKey, "AES");
    }

    @Override
    public String encrypt(String clearText) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] cipherText = cipher.doFinal(clearText.getBytes(StandardCharsets.UTF_8));

            byte[] payload = new byte[iv.length + cipherText.length];
            System.arraycopy(iv, 0, payload, 0, iv.length);
            System.arraycopy(cipherText, 0, payload, iv.length, cipherText.length);
            return PREFIX + Base64.getEncoder().encodeToString(payload);
        } catch (Exception exception) {
            throw new MatrixCommunicationException("Unable to encrypt the message body", exception);
        }
    }

    @Override
    public String decrypt(String cipherText) {
        try {
            byte[] payload = Base64.getDecoder().decode(cipherText.substring(PREFIX.length()));
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, payload, 0, IV_LENGTH));
            byte[] clearText = cipher.doFinal(payload, IV_LENGTH, payload.length - IV_LENGTH);
            return new String(clearText, StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new MatrixCommunicationException("Unable to decrypt the message body", exception);
        }
    }

    @Override
    public boolean isEncrypted(String candidate) {
        return candidate != null && candidate.startsWith(PREFIX);
    }
}
