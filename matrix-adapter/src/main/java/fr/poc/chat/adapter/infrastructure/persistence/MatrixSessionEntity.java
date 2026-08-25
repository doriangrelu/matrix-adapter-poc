package fr.poc.chat.adapter.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Une session Matrix ouverte par l'adapter, conservée d'un redémarrage à l'autre.
 *
 * <p>Ce n'est pas un cache : chaque connexion crée un nouvel appareil Matrix. Sans persistance,
 * l'adapter accumulerait un appareil par redémarrage sur chaque compte, et perdrait le bénéfice
 * d'une identité de session stable.
 */
@Entity
@Table(name = "matrix_session")
public class MatrixSessionEntity {

    @Id
    @Column(name = "localpart", nullable = false, length = 64)
    private String localpart;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "access_token", nullable = false, length = 512)
    private String accessToken;

    @Column(name = "device_id", length = 64)
    private String deviceId;

    /** Requis par JPA. */
    protected MatrixSessionEntity() {
    }

    /**
     * @param localpart   la partie locale Matrix
     * @param userId      l'identité Matrix pleinement qualifiée
     * @param accessToken le jeton à rejouer sur l'API Client-Server
     * @param deviceId    l'appareil associé à la session
     */
    public MatrixSessionEntity(String localpart, String userId, String accessToken, String deviceId) {
        this.localpart = localpart;
        this.userId = userId;
        this.accessToken = accessToken;
        this.deviceId = deviceId;
    }

    /**
     * @return la partie locale Matrix, clé primaire de la table
     */
    public String getLocalpart() {
        return localpart;
    }

    /**
     * @return l'identité Matrix pleinement qualifiée
     */
    public String getUserId() {
        return userId;
    }

    /**
     * @return le jeton d'accès
     */
    public String getAccessToken() {
        return accessToken;
    }

    /**
     * @return l'identifiant d'appareil, éventuellement {@code null}
     */
    public String getDeviceId() {
        return deviceId;
    }
}