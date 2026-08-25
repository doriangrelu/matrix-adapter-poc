package fr.poc.chat.adapter.presentation.security;

import fr.poc.chat.adapter.infrastructure.config.AdapterProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * L'adapter est un micro-service interne : seuls les appelants détenant le secret de service
 * partagé peuvent atteindre son API. L'authentification de l'utilisateur final relève du BFF.
 */
@Component
public class ServiceTokenAuthenticationFilter extends OncePerRequestFilter {

    /** En-tête portant le secret partagé. */
    public static final String SERVICE_TOKEN_HEADER = "X-Service-Token";

    private final String expectedToken;

    /**
     * @param properties porte le secret attendu
     */
    public ServiceTokenAuthenticationFilter(AdapterProperties properties) {
        this.expectedToken = properties.serviceToken();
    }

    /**
     * Seule l'API est protégée.
     *
     * @param request la requête entrante
     * @return {@code true} lorsque la requête doit contourner ce filtre
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    /**
     * Rejette en {@code 401} tout appel d'API qui ne présente pas le secret attendu.
     *
     * @param request     la requête entrante
     * @param response    la réponse en cours de construction
     * @param filterChain la suite de la chaîne
     * @throws ServletException si la chaîne échoue
     * @throws IOException      si la réponse ne peut pas être écrite
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!expectedToken.equals(request.getHeader(SERVICE_TOKEN_HEADER))) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Invalid service token");
            return;
        }
        filterChain.doFilter(request, response);
    }
}