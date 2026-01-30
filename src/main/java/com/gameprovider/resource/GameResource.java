package com.gameprovider.resource;

import com.gameprovider.model.GameLaunchResponse;
import com.gameprovider.model.PlayerSession;
import com.gameprovider.service.GameAuthorizationService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

import static jakarta.ws.rs.core.Response.Status.FORBIDDEN;

@Path("/api/game")
@Produces(MediaType.APPLICATION_JSON)
public class GameResource {

    private final GameAuthorizationService authorizationService;

    @Context
    private ContainerRequestContext requestContext;

    public GameResource(GameAuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }

    @GET
    @Path("/{gameId}/launch")
    @SecurityRequirement(name = "bearerAuth")
    public GameLaunchResponse launchGame(@PathParam("gameId") String gameId) {
        PlayerSession session = getPlayerSession();

        if (!session.getGameId().equals(gameId)) {
            throw new WebApplicationException(
                    "Token game does not match requested game", FORBIDDEN
            );
        }

        authorizationService.authorizeGameAccess(session.getPlatformId(), gameId);

        String gameName = authorizationService.getGameName(gameId);

        return new GameLaunchResponse(
                session.getSessionId(),
                null,
                session.getPlayerId(),
                String.format("Successfully launched %s for player %s via %s",
                        gameName, session.getPlayerId(), session.getPlatformId())
        );
    }

    private PlayerSession getPlayerSession() {
        PlayerSession session = (PlayerSession) requestContext.getProperty("playerSession");
        if (session == null) {
            throw new IllegalStateException("Player session not available - authentication filter did not execute");
        }
        return session;
    }
}
