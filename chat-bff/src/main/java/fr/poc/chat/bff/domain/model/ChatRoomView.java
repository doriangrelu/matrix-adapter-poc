package fr.poc.chat.bff.domain.model;

/**
 * Une conversation telle que le front-end en a besoin.
 *
 * <p>Les salons ne sont pas modélisés par le BFF : cet enregistrement n'est que ce qu'a répondu le
 * backend de chat, et il est reconstruit à chaque requête plutôt que conservé quelque part.
 *
 * @param id   l'identifiant attribué par le backend
 * @param name le nom affiché dans la liste des salons
 */
public record ChatRoomView(String id, String name) {

    /**
     * @throws IllegalArgumentException si l'identifiant est vide
     */
    public ChatRoomView {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("A room requires an id");
        }
        name = (name == null || name.isBlank()) ? id : name;
    }
}