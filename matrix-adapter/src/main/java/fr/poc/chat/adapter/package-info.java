/**
 * Adapter micro-service wrapping a Matrix (Synapse) homeserver.
 *
 * <p>The module is split in four layers and the dependencies always point inwards, towards the
 * domain:
 * <ul>
 *   <li>{@code domain}: model and driven ports, plain Java;</li>
 *   <li>{@code application}: use cases and application services, plain Java;</li>
 *   <li>{@code infrastructure}: implementations of the ports and the Spring wiring;</li>
 *   <li>{@code presentation}: driving adapters (REST, STOMP, service authentication).</li>
 * </ul>
 *
 * <p>Its reason to exist is to keep the Matrix protocol out of the rest of the platform, and to
 * encrypt the message bodies before they reach the homeserver.
 */
package fr.poc.chat.adapter;

