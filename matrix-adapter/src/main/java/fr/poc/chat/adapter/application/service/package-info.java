/**
 * Services applicatifs : le comportement partagé par plusieurs use cases.
 *
 * <p>Un use case n'en appelle jamais un autre. Dès que deux d'entre eux ont besoin de la même
 * orchestration, celle-ci est extraite ici.
 */
package fr.poc.chat.adapter.application.service;