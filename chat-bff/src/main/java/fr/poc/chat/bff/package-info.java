/**
 * Backend For Frontend du POC : il rend le chat en Thymeleaf, authentifie les utilisateurs finaux
 * et expose le point d'entrée STOMP auquel parlent les navigateurs.
 *
 * <p>Il ne porte aucune logique de chat propre : tout est délégué au micro-service adapter au
 * travers du {@code ChatBackendPort}. Le découpage reflète celui de l'adapter, les dépendances
 * pointant vers l'intérieur, c'est-à-dire vers le domaine.
 */
package fr.poc.chat.bff;