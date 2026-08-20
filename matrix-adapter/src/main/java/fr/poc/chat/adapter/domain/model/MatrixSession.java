package fr.poc.chat.adapter.domain.model;

/**
 * An authenticated Matrix session held by the adapter on behalf of a chat user.
 *
 * <p>Chat users never authenticate against Matrix themselves and never see an access token: the
 * adapter logs in for them and keeps the token server side, which is what allows the platform to
 * treat Matrix as an implementation detail.
 *
 * @param userId      the Matrix identity this session acts as
 * @param accessToken the bearer token to replay on the Client-Server API; never leaves the adapter
 * @param deviceId    the device the homeserver associated with the session, may be {@code null}
 */
public record MatrixSession(MatrixUserId userId, String accessToken, String deviceId) {

    /**
     * @throws IllegalArgumentException if the identity or the access token is missing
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
