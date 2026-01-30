package com.gameprovider.resource;

import com.gameprovider.service.JwtTokenService;
import com.gameprovider.service.PlatformRegistry;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.*;
import java.util.stream.Collectors;

import static jakarta.ws.rs.core.Response.Status.INTERNAL_SERVER_ERROR;

@Path("/api/token-simulator")
@Produces(MediaType.APPLICATION_JSON)
public class TokenSimulatorResource {

    private final JwtTokenService jwtTokenService;
    private final PlatformRegistry platformRegistry;

    public TokenSimulatorResource(JwtTokenService jwtTokenService, PlatformRegistry platformRegistry) {
        this.jwtTokenService = jwtTokenService;
        this.platformRegistry = platformRegistry;
    }

    @GET
    @Path("/generate")
    @Produces(MediaType.TEXT_PLAIN)
    public String generateToken(
            @QueryParam("platformId") @NotBlank String platformId,
            @QueryParam("playerId") @NotBlank String playerId,
            @QueryParam("gameId") @NotBlank String gameId) {
        try {
            return jwtTokenService.generateToken(platformId, playerId, gameId);
        } catch (Exception e) {
            throw new WebApplicationException("Failed to generate token: " + e.getMessage(), INTERNAL_SERVER_ERROR);
        }
    }

    @GET
    @Path("/generate-expired")
    @Produces(MediaType.TEXT_PLAIN)
    public String generateExpiredToken(
            @QueryParam("platformId") @NotBlank String platformId,
            @QueryParam("playerId") @NotBlank String playerId,
            @QueryParam("gameId") @NotBlank String gameId) {
        try {
            return jwtTokenService.generateExpiredToken(platformId, playerId, gameId);
        } catch (Exception e) {
            throw new WebApplicationException("Failed to generate token: " + e.getMessage(), INTERNAL_SERVER_ERROR);
        }
    }

    @GET
    @Path("/platforms")
    @Produces(MediaType.APPLICATION_JSON)
    public List<PlatformInfo> listPlatforms() {
        return platformRegistry.getAllPlatforms()
                .stream()
                .map(p -> new PlatformInfo(p.getPlatformId(), p.getName(), p.getAllowedGameIds()))
                .collect(Collectors.toList());
    }

    public static class PlatformInfo {
        public String platformId;
        public String name;
        public Set<String> allowedGameIds;

        public PlatformInfo(String platformId, String name, Set<String> allowedGameIds) {
            this.platformId = platformId;
            this.name = name;
            this.allowedGameIds = allowedGameIds;
        }
    }
}
