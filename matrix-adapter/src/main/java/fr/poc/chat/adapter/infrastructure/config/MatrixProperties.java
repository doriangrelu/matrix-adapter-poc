package fr.poc.chat.adapter.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Homeserver coordinates and the accounts the adapter is allowed to drive.
 *
 * @param baseUrl       base URL of the Client-Server API, e.g. {@code http://synapse:8008}
 * @param serverName    the Matrix server name, used to build fully qualified aliases
 * @param relayUser     localpart of the technical account draining the timeline
 * @param syncTimeoutMs how long the homeserver may hold a sync request open
 * @param room          the single conversation of the POC
 * @param users         every account the adapter provisions and may impersonate, relay included
 */
@ConfigurationProperties(prefix = "matrix")
public record MatrixProperties(String baseUrl,
                               String serverName,
                               String relayUser,
                               int syncTimeoutMs,
                               Room room,
                               List<User> users) {

    /**
     * The conversation backing the POC.
     *
     * @param aliasLocalpart local part of the room alias, e.g. {@code poc-chat}
     * @param displayName    human readable name of the room
     */
    public record Room(String aliasLocalpart, String displayName) {
    }

    /**
     * Matrix credentials of one account.
     *
     * @param localpart the Matrix localpart
     * @param password  the Matrix password, held by the adapter alone
     */
    public record User(String localpart, String password) {
    }

    /**
     * Builds the fully qualified alias of the conversation from its local part and the server
     * name, e.g. {@code #poc-chat:localhost}.
     *
     * @return the alias the homeserver understands
     */
    public String fullRoomAlias() {
        return "#" + room.aliasLocalpart() + ":" + serverName;
    }
}
