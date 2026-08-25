package fr.poc.chat.bff.presentation.ws;

import fr.poc.chat.bff.infrastructure.push.SimpMessagingChatPush;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.messaging.access.intercept.AuthorizationChannelInterceptor;
import org.springframework.security.messaging.access.intercept.MessageMatcherDelegatingAuthorizationManager;
import org.springframework.security.messaging.context.SecurityContextChannelInterceptor;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Spring Security appliqué au canal STOMP.
 *
 * <p>Deux intercepteurs, dans cet ordre :
 * <ol>
 *   <li>{@link SecurityContextChannelInterceptor} rétablit, sur chaque trame, le principal
 *       authentifié pendant le handshake HTTP ;</li>
 *   <li>{@link AuthorizationChannelInterceptor} autorise ensuite la trame au regard des règles
 *       ci-dessous.</li>
 * </ol>
 * L'ordre compte : sans le premier, le second ne verrait jamais qu'un utilisateur anonyme.
 *
 * <p>Le passage au multi-salons n'a rien changé ici, et c'est tout l'intérêt. Comme les messages
 * sont remis sur des destinations utilisateur plutôt que sur un sujet par salon, il n'existe aucun
 * abonnement {@code /topic/rooms/{id}} dont il faudrait vérifier l'appartenance à chaque trame
 * SUBSCRIBE : Spring résout {@code /user/**} contre le principal de la session, si bien qu'un
 * utilisateur ne peut jamais s'abonner qu'à sa propre file.
 *
 * <p>Les intercepteurs sont câblés à la main plutôt que via {@code @EnableWebSocketSecurity}, dont
 * l'intercepteur CSRF attend que le jeton soit porté dans les attributs de session WebSocket, ce
 * qui est fragile avec un WebSocket natif. Le handshake est un GET de même origine authentifié par
 * session, et le CSRF est désactivé pour ce seul chemin dans
 * {@code fr.poc.chat.bff.presentation.security.WebSecurityConfiguration}.
 */
@Configuration
public class WebSocketSecurityConfiguration implements WebSocketMessageBrokerConfigurer {

    /**
     * Enregistre les intercepteurs de sécurité sur le canal entrant.
     *
     * @param registration l'enregistrement du canal
     */
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(
                new SecurityContextChannelInterceptor(),
                new AuthorizationChannelInterceptor(authorizationManager()));
    }

    /**
     * Règles par destination, refus par défaut : une destination non listée est inatteignable, si
     * bien qu'en ajouter une est un acte délibéré.
     *
     * @return le gestionnaire d'autorisation qui garde le canal
     */
    private AuthorizationManager<Message<?>> authorizationManager() {
        return MessageMatcherDelegatingAuthorizationManager.builder()
                // CONNECT, DISCONNECT, battements de cœur : sans destination, mais un utilisateur
                // authentifié reste exigé.
                .nullDestMatcher().authenticated()
                .simpSubscribeDestMatchers("/user" + SimpMessagingChatPush.USER_MESSAGES_QUEUE,
                        "/user/queue/errors").authenticated()
                .simpDestMatchers(ChatWebSocketConfiguration.APPLICATION_PREFIX + "/**").authenticated()
                .anyMessage().denyAll()
                .build();
    }
}