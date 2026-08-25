/**
 * Clients of the adapter micro-service: a REST client for the commands and queries, and a
 * Server-Sent Events consumer for the messages Matrix confirmed.
 *
 * <p>Both speak plain HTTP to the same host. The STOMP client this package used to hold was removed
 * with the adapter's broker: a one-way, service-to-service feed did not need a messaging stack of
 * its own.
 */
package fr.poc.chat.bff.infrastructure.backend;
