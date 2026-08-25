package fr.poc.chat.adapter.application.service;

import fr.poc.chat.adapter.domain.model.ChatMessage;
import fr.poc.chat.adapter.domain.model.RoomEvent;
import fr.poc.chat.adapter.domain.port.MessageCipherPort;

/**
 * Service applicatif : transforme le texte en clair en ce qui est stocké sur le homeserver, et
 * inversement.
 *
 * <p>C'est l'unique point de passage entre les deux représentations d'un message
 * ({@link ChatMessage} en clair, {@link RoomEvent} tel que stocké), ce qui permet d'affirmer que
 * rien n'atteint Synapse en clair.
 *
 * <p>Partagé par les use cases d'envoi, d'historique et de relais : d'où un service applicatif
 * plutôt qu'un use case appelant un autre use case.
 */
public class MessageProtectionService {

    private final MessageCipherPort cipher;

    /**
     * @param cipher le chiffrement côté serveur à appliquer
     */
    public MessageProtectionService(MessageCipherPort cipher) {
        this.cipher = cipher;
    }

    /**
     * Prépare un corps à destination du homeserver.
     *
     * @param clearText le texte saisi par l'utilisateur
     * @return le chiffré à confier à la passerelle Matrix
     */
    public String protect(String clearText) {
        return cipher.encrypt(clearText);
    }

    /**
     * Révèle un événement qui revient du homeserver.
     *
     * <p>Les corps qui n'ont pas été produits par ce chiffrement sont transmis tels quels, afin
     * qu'un salon contenant des messages anciens ou étrangers reste lisible.
     *
     * @param event l'événement tel qu'il est stocké sur le homeserver
     * @return le même message, corps en clair
     */
    public ChatMessage reveal(RoomEvent event) {
        String stored = event.storedBody();
        String body = cipher.isEncrypted(stored) ? cipher.decrypt(stored) : stored;
        return new ChatMessage(event.eventId(), event.roomId(), event.sender(), body, event.sentAt());
    }
}