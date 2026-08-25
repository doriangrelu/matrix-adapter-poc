/**
 * Micro-service adapter encapsulant un homeserver Matrix.
 *
 * <p>Le module est découpé en quatre couches, les dépendances pointant toujours vers l'intérieur,
 * c'est-à-dire vers le domaine :
 * <ul>
 *   <li>{@code domain} : modèle et ports secondaires, en Java pur ;</li>
 *   <li>{@code application} : use cases et services applicatifs, en Java pur ;</li>
 *   <li>{@code infrastructure} : implémentations des ports et assemblage Spring ;</li>
 *   <li>{@code presentation} : adaptateurs primaires (REST, flux d'événements, authentification
 *       de service).</li>
 * </ul>
 *
 * <p>Sa raison d'être est de tenir le protocole Matrix à l'écart du reste de la plateforme. Ce
 * qu'il ne fait volontairement <em>pas</em>, c'est réimplémenter ce que Matrix fournit déjà : les
 * salons et l'appartenance appartiennent au homeserver, et l'adapter ne tient aucune table de
 * salons.
 */
package fr.poc.chat.adapter;