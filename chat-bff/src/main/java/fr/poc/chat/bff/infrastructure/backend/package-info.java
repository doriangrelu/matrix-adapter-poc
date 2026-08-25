/**
 * Clients du micro-service adapter : un client REST pour les commandes et les requêtes, et un
 * consommateur de Server-Sent Events pour les messages confirmés par Matrix.
 *
 * <p>Les deux parlent du HTTP simple au même hôte. Le client STOMP que ce package contenait
 * autrefois a disparu avec le broker de l'adapter : un flux unidirectionnel de service à service
 * n'avait pas besoin d'une pile de messagerie à lui.
 */
package fr.poc.chat.bff.infrastructure.backend;