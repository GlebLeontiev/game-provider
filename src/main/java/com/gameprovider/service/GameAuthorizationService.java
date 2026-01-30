package com.gameprovider.service;

import com.gameprovider.exception.ForbiddenException;
import com.gameprovider.model.PlatformConfig;
import java.util.*;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GameAuthorizationService {

    private static final String GAME_SLOT_1 = "slot-game-1";
    private static final String GAME_ROULETTE_1 = "roulette-1";
    private static final String GAME_POKER_1 = "poker-1";

    // in-memory storage used for POC demonstration, in real environment data will be stored in DB
    private static final Map<String, String> AVAILABLE_GAMES = new HashMap<>();

    static {
        AVAILABLE_GAMES.put(GAME_SLOT_1, "Lucky Slots");
        AVAILABLE_GAMES.put(GAME_ROULETTE_1, "European Roulette");
        AVAILABLE_GAMES.put(GAME_POKER_1, "Texas Hold'em Poker");
    }

    private final PlatformRegistry platformRegistry;

    public GameAuthorizationService(PlatformRegistry platformRegistry) {
        this.platformRegistry = platformRegistry;
    }

    public void authorizeGameAccess(String platformId, String gameId) {
        PlatformConfig platform = platformRegistry.getPlatform(platformId);

        validateGameExists(gameId);

        if (!platform.getAllowedGameIds().contains(gameId)) {
            throw new ForbiddenException(
                    String.format("Game '%s' is not permitted for platform '%s'", gameId, platform.getName())
            );
        }
    }

    private void validateGameExists(String gameId) {
        if (!AVAILABLE_GAMES.containsKey(gameId)) {
            throw new ForbiddenException("Game does not exist: " + gameId);
        }
    }

    public String getGameName(String gameId) {
        return AVAILABLE_GAMES.getOrDefault(gameId, "Unknown Game");
    }
}
