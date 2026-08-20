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
 * The adapter is an internal micro-service: only callers holding the shared service token may
 * reach its API. End user authentication is the responsibility of the BFF.
 */
@Component
public class ServiceTokenAuthenticationFilter extends OncePerRequestFilter {

    /** Header carrying the shared secret, on HTTP as well as on STOMP CONNECT. */
    public static final String SERVICE_TOKEN_HEADER = "X-Service-Token";

    private final String expectedToken;

    /**
     * @param properties holds the expected secret
     */
    public ServiceTokenAuthenticationFilter(AdapterProperties properties) {
        this.expectedToken = properties.serviceToken();
    }

    /**
     * Only the API is protected: the WebSocket handshake has its own check on the CONNECT frame.
     *
     * @param request the incoming request
     * @return {@code true} when the request must skip this filter
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    /**
     * Rejects with {@code 401} any API call that does not present the expected secret.
     *
     * @param request     the incoming request
     * @param response    the response being built
     * @param filterChain the rest of the chain
     * @throws ServletException if the chain fails
     * @throws IOException      if the response cannot be written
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
