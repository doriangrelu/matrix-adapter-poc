/**
 * Adapter micro-service wrapping a Matrix homeserver.
 *
 * <p>The module is split in four layers and the dependencies always point inwards, towards the
 * domain:
 * <ul>
 *   <li>{@code domain}: model and driven ports, plain Java;</li>
 *   <li>{@code application}: use cases and application services, plain Java;</li>
 *   <li>{@code infrastructure}: implementations of the ports and the Spring wiring;</li>
 *   <li>{@code presentation}: driving adapters (REST, event stream, service authentication).</li>
 * </ul>
 *
 * <p>Its reason to exist is to keep the Matrix protocol out of the rest of the platform. What it
 * deliberately does <em>not</em> do is reimplement what Matrix already provides: rooms, membership
 * and encryption are the homeserver's, reached through a Pantalaimon proxy that terminates the
 * Olm/Megolm encryption on our own infrastructure. There is no cryptography in this module, and no
 * room table either.
 */
package fr.poc.chat.adapter;
