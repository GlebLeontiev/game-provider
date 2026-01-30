package com.gameprovider.service;

import com.gameprovider.exception.UnauthorizedException;
import com.gameprovider.model.PlatformConfig;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;

@ApplicationScoped
public class PlatformRegistry {

    // Game Platform identifications
    private static final String PLATFORM_A_ID = "platform-a";
    private static final String PLATFORM_A_NAME = "Casino Royale";
    private static final String PLATFORM_A_KEY_PATH = "keys/platform-a-public.pem";

    private static final String PLATFORM_B_ID = "platform-b";
    private static final String PLATFORM_B_NAME = "BetGaming";
    private static final String PLATFORM_B_KEY_PATH = "keys/platform-b-public.pem";

    private static final String PLATFORM_C_ID = "platform-c";
    private static final String PLATFORM_C_NAME = "2xBet";
    private static final String PLATFORM_C_KEY_PATH = "keys/platform-c-public.pem";

    // games of Game Provider
    private static final String GAME_SLOT_1 = "slot-game-1";
    private static final String GAME_ROULETTE_1 = "roulette-1";
    private static final String GAME_POKER_1 = "poker-1";

    private static final String ALGORITHM_RSA = "RSA";
    private static final String PEM_PUBLIC_KEY_BEGIN = "-----BEGIN PUBLIC KEY-----";
    private static final String PEM_PUBLIC_KEY_END = "-----END PUBLIC KEY-----";

    // in-memory storage used for POC demonstration, in real environment data will be stored in DB
    private final Map<String, PlatformConfig> platforms = new HashMap<>();

    @PostConstruct
    public void init() {
        registerPlatform(
                PLATFORM_A_ID, PLATFORM_A_NAME, PLATFORM_A_KEY_PATH, // platform info
                Set.of(GAME_SLOT_1, GAME_ROULETTE_1) // permitted games
        );

        registerPlatform(
                PLATFORM_B_ID, PLATFORM_B_NAME, PLATFORM_B_KEY_PATH, // platform info
                Set.of(GAME_SLOT_1, GAME_POKER_1) // permitted games
        );

        registerPlatform(
                PLATFORM_C_ID, PLATFORM_C_NAME, PLATFORM_C_KEY_PATH, // platform info
                Set.of(GAME_ROULETTE_1) // permitted games
        );
    }

    private void registerPlatform(String platformId, String name, String publicKeyPath, Set<String> allowedGameIds) {
        try {
            PublicKey publicKey = loadPublicKey(publicKeyPath);
            PlatformConfig config = new PlatformConfig(platformId, name, publicKey, allowedGameIds);
            platforms.put(platformId, config);
        } catch (Exception e) {
            throw new RuntimeException("Failed to register platform: " + platformId, e);
        }
    }

    public PlatformConfig getPlatform(String platformId) {
        PlatformConfig config = platforms.get(platformId);
        if (config == null) {
            throw new UnauthorizedException("Unknown platform: " + platformId);
        }
        return config;
    }

    public PublicKey getPublicKey(String platformId) {
        return getPlatform(platformId).getPublicKey();
    }

    public boolean platformExists(String platformId) {
        return platforms.containsKey(platformId);
    }

    public Collection<PlatformConfig> getAllPlatforms() {
        return platforms.values();
    }

    private PublicKey loadPublicKey(String resourcePath) throws Exception {
        String pemContent = loadResource(resourcePath);
        String base64Key = pemContent
                .replace(PEM_PUBLIC_KEY_BEGIN, "")
                .replace(PEM_PUBLIC_KEY_END, "")
                .replaceAll("\\s+", "");

        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM_RSA);
        return keyFactory.generatePublic(keySpec);
    }

    private String loadResource(String resourcePath) throws IOException {
        InputStream is = getClass().getResourceAsStream("/" + resourcePath);
        if (is == null) {
            throw new IOException("Resource not found: " + resourcePath);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        }
    }
}
