/**
 * Sécurité HTTP du BFF : authentification par formulaire sur les comptes stockés dans PostgreSQL.
 * Le handshake WebSocket traverse la même chaîne de filtres, ce qui fait qu'une session STOMP
 * hérite de son principal authentifié, et les sessions HTTP elles-mêmes sont persistées par Spring
 * Session plutôt que détenues par le conteneur de servlets.
 */
package fr.poc.chat.bff.presentation.security;