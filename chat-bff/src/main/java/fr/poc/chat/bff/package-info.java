/**
 * Backend For Frontend of the POC: it renders the Thymeleaf chat, authenticates the end users and
 * exposes the STOMP endpoint the browsers talk to.
 *
 * <p>It holds no chat logic of its own: everything is delegated to the adapter micro-service
 * through the {@code ChatBackendPort}. The layering mirrors the adapter's, dependencies pointing
 * inwards towards the domain.
 */
package fr.poc.chat.bff;

