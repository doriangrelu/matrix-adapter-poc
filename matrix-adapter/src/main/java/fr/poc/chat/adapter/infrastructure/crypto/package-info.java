/**
 * Server side encryption of the message bodies, with a key owned by the adapter.
 *
 * <p>Matrix's own end-to-end encryption is out of reach from Java — libolm is end of life and the
 * Pantalaimon proxy that used to bridge that gap is archived — so the adapter ciphers the bodies
 * itself. The homeserver stays blind either way; the difference is that the trust boundary stops
 * at this service rather than at the user's device.
 */
package fr.poc.chat.adapter.infrastructure.crypto;
