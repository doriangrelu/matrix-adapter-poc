/**
 * Server-Sent Events stream through which the adapter publishes what it read back from Matrix.
 *
 * <p>It replaces the STOMP broker the adapter used to run: the traffic is one-way and
 * service-to-service, so plain HTTP streaming is enough and removes a whole messaging stack from
 * this side of the system.
 */
package fr.poc.chat.adapter.infrastructure.stream;
