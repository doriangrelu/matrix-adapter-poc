/**
 * Chiffrement des corps de messages côté serveur, avec une clé qui appartient à l'adapter.
 *
 * <p>Le chiffrement de bout en bout propre à Matrix est hors de portée depuis Java — libolm est en
 * fin de vie et le proxy Pantalaimon qui comblait ce manque est archivé — donc l'adapter chiffre
 * les corps lui-même. Le homeserver reste aveugle dans les deux cas ; la différence est que la
 * frontière de confiance s'arrête à ce service plutôt qu'à l'appareil de l'utilisateur.
 */
package fr.poc.chat.adapter.infrastructure.crypto;