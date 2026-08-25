package fr.poc.chat.adapter.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * A chat user the adapter may impersonate, with the Matrix password it replays on their behalf.
 */
@Entity
@Table(name = "chat_user")
public class ChatUserEntity {

    @Id
    @Column(name = "localpart", nullable = false, length = 64)
    private String localpart;

    @Column(name = "matrix_password", nullable = false)
    private String matrixPassword;

    /** Required by JPA. */
    protected ChatUserEntity() {
    }

    /**
     * @return the Matrix localpart, primary key of the table
     */
    public String getLocalpart() {
        return localpart;
    }

    /**
     * @return the Matrix password of that user
     */
    public String getMatrixPassword() {
        return matrixPassword;
    }
}
