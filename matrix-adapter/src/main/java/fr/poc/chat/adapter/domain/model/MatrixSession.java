package fr.poc.chat.adapter.domain.model;

/**
 * Session Matrix authentifiée, détenue par l'adapter pour le compte d'un utilisateur du chat.
 *
 * <p>Les utilisateurs ne s'authentifient jamais eux-mêmes auprès de Matrix et ne voient jamais de
 * jeton d'accès : l'adapter se connecte à leur place et garde le jeton côté serveur. C'est ce qui
 * permet à la plateforme de traiter Matrix comme un détail d'implémentation.
 *
 * @param userId      l'identité Matrix sous laquelle agit cette session
 * @param accessToken le jeton à rejouer sur l'API Client-Server ; ne quitte jamais l'adapter
 * @param deviceId    l'appareil que le homeserver a associé à la session, éventuellement {@code null}
 */
public record MatrixSession(MatrixUserId userId, String accessToken, String deviceId) {

    /**
     * @throws IllegalArgumentException si l'identité ou le jeton d'accès manque
     */
    public MatrixSession {
        if (userId == null) {
            throw new IllegalArgumentException("A session requires a user id");
        }
        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalArgumentException("A session requires an access token");
        }
    }
}