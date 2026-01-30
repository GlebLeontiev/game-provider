package com.gameprovider.filter;

import com.gameprovider.exception.UnauthorizedException;
import com.gameprovider.model.ErrorResponse;
import com.gameprovider.model.PlayerSession;
import com.gameprovider.service.JwtTokenService;
import jakarta.annotation.Priority;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.Provider;

import java.util.List;

@Provider
@Priority(400)
public class GameAuthenticationFilter implements ContainerRequestFilter {

    private static final String API_GAME_PATH = "/api/game";
    private static final String PLAYER_SESSION_PROPERTY = "playerSession";
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenService jwtTokenService;

    public GameAuthenticationFilter(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    public void filter(ContainerRequestContext requestContext) {
        String path = requestContext.getUriInfo().getPath();

        if (!path.startsWith(API_GAME_PATH)) {
            return;
        }

        String token = extractToken(requestContext);

        try {
            PlayerSession session = jwtTokenService.validateToken(token);
            requestContext.setProperty(PLAYER_SESSION_PROPERTY, session);
        } catch (UnauthorizedException e) {
            ErrorResponse error = new ErrorResponse(
                    Status.UNAUTHORIZED.getStatusCode(),
                    Status.UNAUTHORIZED.getReasonPhrase(),
                    e.getMessage()
            );
            requestContext.abortWith(
                    Response.status(Status.UNAUTHORIZED)
                            .type(MediaType.APPLICATION_JSON_TYPE)
                            .entity(error)
                            .build()
            );
        }
    }

    private String extractToken(ContainerRequestContext requestContext) {
        MultivaluedMap<String, String> headers = requestContext.getHeaders();
        List<String> authHeaders = headers.get(AUTHORIZATION_HEADER);

        if (authHeaders == null || authHeaders.isEmpty()) {
            return null;
        }

        String authHeader = authHeaders.get(0);

        if (authHeader.startsWith(BEARER_PREFIX)) {
            return authHeader.substring(BEARER_PREFIX.length()).trim();
        }

        return authHeader;
    }
}
