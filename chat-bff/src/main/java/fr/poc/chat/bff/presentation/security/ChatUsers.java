package fr.poc.chat.bff.presentation.security;

/**
 * The POC identities. The BFF user names are also the Matrix localparts the adapter impersonates.
 */
public final class ChatUsers {

    public static final String ALICE = "alice";
    public static final String BOB = "bob";

    /** Technical account draining the timeline; it never appears in the conversation. */
    public static final String RELAY_LOCALPART = "poc-relay";

    private ChatUsers() {
    }
}
