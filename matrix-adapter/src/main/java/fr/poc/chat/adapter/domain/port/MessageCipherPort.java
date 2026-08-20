package fr.poc.chat.adapter.domain.port;

/**
 * Driven port for the server-side encryption of message bodies.
 *
 * <p>The key belongs to the adapter: clients never hold it, so this is <em>not</em> end-to-end
 * encryption. What it buys is that the homeserver, its database and its backups only ever contain
 * ciphertext; what it does not buy is confidentiality against whoever operates the adapter.
 */
public interface MessageCipherPort {

    /**
     * Encrypts a body on its way to the homeserver.
     *
     * @param clearText the text the user typed
     * @return a self-describing ciphertext, recognisable by {@link #isEncrypted(String)}
     */
    String encrypt(String clearText);

    /**
     * Decrypts a body coming back from the homeserver.
     *
     * @param cipherText a ciphertext previously produced by {@link #encrypt(String)}
     * @return the original clear text
     */
    String decrypt(String cipherText);

    /**
     * Tells whether a stored body was produced by this cipher.
     *
     * <p>Bodies written by another client, or before encryption was introduced, are clear text and
     * must be left alone rather than fed to {@link #decrypt(String)}.
     *
     * @param candidate the body as stored on the homeserver
     * @return {@code true} if it can be deciphered
     */
    boolean isEncrypted(String candidate);
}
