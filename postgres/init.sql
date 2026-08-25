-- Schema of the POC, created once by Postgres itself when the volume is empty.
-- Creating everything here rather than from the applications avoids two services
-- racing to initialise the same database at boot.

-- ---------------------------------------------------------------------------
-- matrix-adapter
-- ---------------------------------------------------------------------------

-- Chat users the adapter may impersonate, with their Matrix credentials.
CREATE TABLE chat_user (
    localpart       VARCHAR(64)  PRIMARY KEY,
    matrix_password VARCHAR(255) NOT NULL
);

-- Matrix sessions opened by the adapter. Persisting them matters more than it
-- looks: re-logging in would create a new Pantalaimon device, which would not
-- hold the Megolm keys of the messages already exchanged.
CREATE TABLE matrix_session (
    localpart    VARCHAR(64)  PRIMARY KEY,
    user_id      VARCHAR(255) NOT NULL,
    access_token VARCHAR(512) NOT NULL,
    device_id    VARCHAR(64),
    CONSTRAINT fk_matrix_session_user FOREIGN KEY (localpart) REFERENCES chat_user (localpart)
);

-- Sync cursor of each relay loop, so a restart resumes where it stopped
-- instead of replaying or skipping the timeline.
CREATE TABLE sync_cursor (
    localpart  VARCHAR(64) PRIMARY KEY,
    next_batch VARCHAR(512) NOT NULL,
    CONSTRAINT fk_sync_cursor_user FOREIGN KEY (localpart) REFERENCES chat_user (localpart)
);

INSERT INTO chat_user (localpart, matrix_password) VALUES
    ('alice', 'alice-matrix-secret'),
    ('bob',   'bob-matrix-secret'),
    ('carol', 'carol-matrix-secret');

-- ---------------------------------------------------------------------------
-- chat-bff : Spring Security JDBC accounts
-- ---------------------------------------------------------------------------

CREATE TABLE users (
    username VARCHAR(50)  PRIMARY KEY,
    password VARCHAR(500) NOT NULL,
    enabled  BOOLEAN      NOT NULL
);

CREATE TABLE authorities (
    username  VARCHAR(50) NOT NULL,
    authority VARCHAR(50) NOT NULL,
    CONSTRAINT fk_authorities_users FOREIGN KEY (username) REFERENCES users (username)
);

CREATE UNIQUE INDEX ix_auth_username ON authorities (username, authority);

-- Passwords are bcrypt hashes of alice123 / bob123 / carol123.
INSERT INTO users (username, password, enabled) VALUES
    ('alice', '{bcrypt}$2a$10$jodrQZuk52C8FBQygStsi.QW6TDeRBpJe8bzsv7mdHvN8v8LJA0am', true),
    ('bob',   '{bcrypt}$2a$10$R3jvliThTq38MyQJWSaGnOZhd4MmCiGYP0DoQiNNiwZdozL9nNz4S', true),
    ('carol', '{bcrypt}$2a$10$9pRCV.ZH9T2c7G9f2FJK/eDyJMAiUhpMb1bLwrq6CpspMHDhOMgG6', true);

INSERT INTO authorities (username, authority) VALUES
    ('alice', 'ROLE_USER'),
    ('bob',   'ROLE_USER'),
    ('carol', 'ROLE_USER');

-- ---------------------------------------------------------------------------
-- chat-bff : Spring Session JDBC (HTTP sessions leave the servlet container)
-- ---------------------------------------------------------------------------

CREATE TABLE SPRING_SESSION (
    PRIMARY_ID            CHAR(36) NOT NULL,
    SESSION_ID            CHAR(36) NOT NULL,
    CREATION_TIME         BIGINT   NOT NULL,
    LAST_ACCESS_TIME      BIGINT   NOT NULL,
    MAX_INACTIVE_INTERVAL INT      NOT NULL,
    EXPIRY_TIME           BIGINT   NOT NULL,
    PRINCIPAL_NAME        VARCHAR(100),
    CONSTRAINT SPRING_SESSION_PK PRIMARY KEY (PRIMARY_ID)
);

CREATE UNIQUE INDEX SPRING_SESSION_IX1 ON SPRING_SESSION (SESSION_ID);
CREATE INDEX SPRING_SESSION_IX2 ON SPRING_SESSION (EXPIRY_TIME);
CREATE INDEX SPRING_SESSION_IX3 ON SPRING_SESSION (PRINCIPAL_NAME);

CREATE TABLE SPRING_SESSION_ATTRIBUTES (
    SESSION_PRIMARY_ID CHAR(36)     NOT NULL,
    ATTRIBUTE_NAME     VARCHAR(200) NOT NULL,
    ATTRIBUTE_BYTES    BYTEA        NOT NULL,
    CONSTRAINT SPRING_SESSION_ATTRIBUTES_PK PRIMARY KEY (SESSION_PRIMARY_ID, ATTRIBUTE_NAME),
    CONSTRAINT SPRING_SESSION_ATTRIBUTES_FK FOREIGN KEY (SESSION_PRIMARY_ID)
        REFERENCES SPRING_SESSION (PRIMARY_ID) ON DELETE CASCADE
);
