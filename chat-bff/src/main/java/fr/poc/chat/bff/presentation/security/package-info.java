/**
 * HTTP security of the BFF: form login over the in-memory POC users. The WebSocket handshake goes
 * through the same filter chain, which is how a STOMP session inherits its authenticated
 * principal.
 */
package fr.poc.chat.bff.presentation.security;

