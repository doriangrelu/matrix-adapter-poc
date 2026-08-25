/**
 * Flux Server-Sent Events par lequel l'adapter publie ce qu'il a relu depuis Matrix.
 *
 * <p>Il remplace le broker STOMP que l'adapter faisait tourner : le trafic est unidirectionnel et
 * de service à service, donc un simple flux HTTP suffit et retire toute une pile de messagerie de
 * ce côté du système.
 */
package fr.poc.chat.adapter.infrastructure.stream;