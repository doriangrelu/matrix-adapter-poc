/**
 * Database implementations of the driven ports that used to be held in memory: chat users, Matrix
 * sessions and sync cursors all live in PostgreSQL.
 *
 * <p>The schema itself is created by the database container, not by the applications, so that two
 * services starting at once never race to initialise it.
 */
package fr.poc.chat.adapter.infrastructure.persistence;
