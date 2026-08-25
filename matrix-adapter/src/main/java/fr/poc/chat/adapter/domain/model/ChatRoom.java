package fr.poc.chat.adapter.domain.model;

/**
 * Une conversation, telle que Matrix la décrit.
 *
 * <p>Les salons ne sont pas gérés par l'adapter : ils sont créés, nommés et rejoints sur le
 * homeserver, et cet enregistrement n'est que la projection de ce que Matrix répond. Rien à leur
 * sujet n'est mis en cache.
 *
 * @param id   l'identifiant attribué par le homeserver
 * @param name le nom affiché du salon, ou son identifiant quand le salon n'a pas de nom
 */
public record ChatRoom(RoomId id, String name) {

    /**
     * @throws IllegalArgumentException si l'identifiant manque
     */
    public ChatRoom {
        if (id == null) {
            throw new IllegalArgumentException("A room requires an id");
        }
        name = (name == null || name.isBlank()) ? id.value() : name;
    }
}