/**
 * HTTP security of the BFF: form login over the accounts stored in PostgreSQL. The WebSocket
 * handshake goes through the same filter chain, which is how a STOMP session inherits its
 * authenticated principal, and HTTP sessions themselves are persisted by Spring Session rather than
 * held by the servlet container.
 */
package fr.poc.chat.bff.presentation.security;
