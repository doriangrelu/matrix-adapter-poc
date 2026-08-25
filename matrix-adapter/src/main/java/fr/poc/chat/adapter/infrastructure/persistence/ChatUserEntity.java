package fr.poc.chat.adapter.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Un utilisateur du chat que l'adapter a le droit d'incarner, avec le mot de passe Matrix qu'il
 * rejoue en son nom.
 */
@Entity
@Table(name = "chat_user")
public class ChatUserEntity {

    @Id
    @Column(name = "localpart", nullable = false, length = 64)
    private String localpart;

    @Column(name = "matrix_password", nullable = false)
    private String matrixPassword;

    /** Requis par JPA. */
    protected ChatUserEntity() {
    }

    /**
     * @return la partie locale Matrix, clé primaire de la table
     */
    public String getLocalpart() {
        return localpart;
    }

    /**
     * @return le mot de passe Matrix de cet utilisateur
     */
    public String getMatrixPassword() {
        return matrixPassword;
    }
}