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
 * Chiffrement des corps de messages côté serveur : AES-256-GCM avec une clé qui appartient à
 * l'adapter.
 *
 * <p>Le homeserver ne stocke donc jamais que du chiffré, tandis que les clients continuent de
 * recevoir du texte en clair : il ne s'agit volontairement <em>pas</em> de chiffrement de bout en
 * bout.
 *
 * <p>GCM est un mode authentifié : un corps altéré dans la base du homeserver échoue au
 * déchiffrement au lieu de revenir modifié. Un vecteur d'initialisation aléatoire par message fait
 * que le même texte ne produit jamais deux fois le même chiffré.
 *
 * <p>Format : {@code enc:v1:base64(iv ‖ chiffré ‖ tag)}.
 */
public class AesGcmMessageCipher implements MessageCipherPort {

    private static final String PREFIX = "enc:v1:";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;

    private final SecretKey key;
    private final SecureRandom random = new SecureRandom();

    /**
     * @param base64Key la clé AES, 32 octets, encodée en base64
     * @throws IllegalArgumentException si la clé n'est pas du base64 valide ou ne fait pas 32
     *                                  octets, afin qu'une clé mal configurée échoue au démarrage
     *                                  plutôt qu'au premier message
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