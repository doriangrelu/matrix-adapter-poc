package fr.poc.chat.bff.presentation.web.dto;

import fr.poc.chat.bff.domain.model.ChatMessageView;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * A history line, ready to be rendered by Thymeleaf.
 *
 * <p>Formatting happens here rather than in the template, so the view stays free of any logic.
 * The time zone is the server's, which is why the containers run with an explicit {@code TZ}.
 *
 * @param author user name of the author
 * @param body   the clear text
 * @param time   the sending time, already formatted as {@code HH:mm}
 * @param mine   whether the line was written by the user currently reading the page
 */
public record MessageLine(String author, String body, String time, boolean mine) {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm")
            .withZone(ZoneId.systemDefault());

    /**
     * @param message     the message to render
     * @param currentUser the user reading the page, to tell their own lines apart
     * @return the formatted line
     */
    public static MessageLine from(ChatMessageView message, String currentUser) {
        return new MessageLine(message.author(),
                message.body(),
                TIME_FORMAT.format(message.sentAt()),
                message.author().equals(currentUser));
    }
}
