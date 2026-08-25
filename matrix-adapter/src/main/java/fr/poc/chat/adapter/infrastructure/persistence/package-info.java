/**
 * Implémentations en base des ports secondaires qui étaient auparavant tenus en mémoire :
 * utilisateurs du chat, sessions Matrix et curseurs de synchronisation vivent tous dans
 * PostgreSQL.
 *
 * <p>Le schéma lui-même est créé par le conteneur de base de données, pas par les applications,
 * afin que deux services démarrant en même temps ne se disputent jamais son initialisation.
 */
package fr.poc.chat.adapter.infrastructure.persistence;