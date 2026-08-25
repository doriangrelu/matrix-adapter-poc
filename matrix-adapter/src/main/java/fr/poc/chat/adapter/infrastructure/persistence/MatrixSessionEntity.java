package fr.poc.chat.adapter.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * A Matrix session opened by the adapter, kept across restarts.
 *
 * <p>This is not a cache: logging in again would create a new device on the encryption proxy, and
 * a new device holds none of the Megolm keys of the messages already exchanged. Losing this row
 * means losing the ability to read past conversations.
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

    /** Required by JPA. */
    protected MatrixSessionEntity() {
    }

    /**
     * @param localpart   the Matrix localpart
     * @param userId      the fully qualified Matrix identity
     * @param accessToken the token to replay on the Client-Server API
     * @param deviceId    the device the proxy associated with the session
     */
    public MatrixSessionEntity(String localpart, String userId, String accessToken, String deviceId) {
        this.localpart = localpart;
        this.userId = userId;
        this.accessToken = accessToken;
        this.deviceId = deviceId;
    }

    /**
     * @return the Matrix localpart, primary key of the table
     */
    public String getLocalpart() {
        return localpart;
    }

    /**
     * @return the fully qualified Matrix identity
     */
    public String getUserId() {
        return userId;
    }

    /**
     * @return the access token
     */
    public String getAccessToken() {
        return accessToken;
    }

    /**
     * @return the device id, possibly {@code null}
     */
    public String getDeviceId() {
        return deviceId;
    }
}
