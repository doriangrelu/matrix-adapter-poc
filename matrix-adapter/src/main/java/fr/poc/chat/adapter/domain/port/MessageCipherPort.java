package fr.poc.chat.adapter.domain.port;

/**
 * Port secondaire assurant le chiffrement des corps de messages côté serveur.
 *
 * <p>La clé appartient à l'adapter : les clients ne la détiennent jamais, il ne s'agit donc
 * <em>pas</em> de chiffrement de bout en bout. Ce que cela apporte, c'est que le homeserver, sa
 * base et ses sauvegardes ne contiennent jamais que du chiffré ; ce que cela n'apporte pas, c'est
 * la confidentialité vis-à-vis de qui exploite l'adapter.
 *
 * <p>Matrix possède son propre chiffrement de bout en bout, mais l'atteindre depuis Java
 * supposerait une implémentation d'Olm/Megolm qui n'existe pas sur cette plateforme : libolm est
 * en fin de vie, et le proxy qui comblait ce manque (Pantalaimon) est archivé. Chiffrer les corps
 * nous-mêmes est la façon honnête de garder le homeserver aveugle en conservant la cryptographie
 * de notre côté.
 */
public interface MessageCipherPort {

    /**
     * Chiffre un corps sur le chemin du homeserver.
     *
     * @param clearText le texte saisi par l'utilisateur
     * @return un chiffré auto-descriptif, reconnaissable par {@link #isEncrypted(String)}
     */
    String encrypt(String clearText);

    /**
     * Déchiffre un corps qui revient du homeserver.
     *
     * @param cipherText un chiffré précédemment produit par {@link #encrypt(String)}
     * @return le texte en clair d'origine
     */
    String decrypt(String cipherText);

    /**
     * Indique si un corps stocké a été produit par ce chiffrement.
     *
     * <p>Les corps écrits par un autre client, ou avant l'introduction du chiffrement, sont en
     * clair et doivent être laissés tels quels plutôt que passés à {@link #decrypt(String)}.
     *
     * @param candidate le corps tel qu'il est stocké sur le homeserver
     * @return {@code true} s'il peut être déchiffré
     */
    boolean isEncrypted(String candidate);
}