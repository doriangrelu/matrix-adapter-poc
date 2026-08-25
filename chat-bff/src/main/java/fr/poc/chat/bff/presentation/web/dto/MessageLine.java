package fr.poc.chat.bff.presentation.web.dto;

import fr.poc.chat.bff.domain.model.ChatMessageView;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Une ligne d'historique, prête à être rendue par Thymeleaf.
 *
 * <p>Le formatage a lieu ici plutôt que dans le gabarit, afin que la vue reste dépourvue de
 * logique. Le fuseau horaire est celui du serveur, d'où le {@code TZ} explicite des conteneurs.
 *
 * @param author le nom d'utilisateur de l'auteur
 * @param body   le texte en clair
 * @param time   l'heure d'envoi, déjà formatée en {@code HH:mm}
 * @param mine   indique si la ligne a été écrite par l'utilisateur qui lit la page
 */
public record MessageLine(String author, String body, String time, boolean mine) {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm")
            .withZone(ZoneId.systemDefault());

    /**
     * @param message     le message à rendre
     * @param currentUser l'utilisateur qui lit la page, pour distinguer ses propres lignes
     * @return la ligne formatée
     */
    public static MessageLine from(ChatMessageView message, String currentUser) {
        return new MessageLine(message.author(),
                message.body(),
                TIME_FORMAT.format(message.sentAt()),
                message.author().equals(currentUser));
    }
}