package com.gameprovider.service;

import com.gameprovider.exception.UnauthorizedException;
import com.gameprovider.model.PlayerSession;
import io.smallrye.jwt.build.Jwt;
import org.jose4j.jwt.JwtClaims;
import org.jose4j.jwt.consumer.InvalidJwtException;
import org.jose4j.jwt.consumer.JwtConsumer;
import org.jose4j.jwt.consumer.JwtConsumerBuilder;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class JwtTokenService {

    private static final String ISSUER_PREFIX = "platform-";
    private static final int TOKEN_EXPIRY_SECONDS = 3600;

    private static final String KEYS_DIR = "keys/";
    private static final String PRIVATE_KEY_SUFFIX = "-private.pem";

    private static final String CLAIM_PLATFORM_ID = "platformId";
    private static final String CLAIM_GAME_ID = "gameId";
    private static final String CLAIM_SESSION_ID = "sessionId";
    private static final String CLAIM_SUBJECT = "sub";

    private static final String PEM_RSA_PRIVATE_KEY_BEGIN = "-----BEGIN RSA PRIVATE KEY-----";
    private static final String PEM_PRIVATE_KEY_BEGIN = "-----BEGIN PRIVATE KEY-----";
    private static final String PEM_RSA_PRIVATE_KEY_END = "-----END RSA PRIVATE KEY-----";
    private static final String PEM_PRIVATE_KEY_END = "-----END PRIVATE KEY-----";
    private static final String ALGORITHM_RSA = "RSA";

    private static final String ERROR_MSG_EXPIRED = "expired";

    private final PlatformRegistry platformRegistry;

    public JwtTokenService(PlatformRegistry platformRegistry) {
        this.platformRegistry = platformRegistry;
    }

    public String generateToken(String platformId, String playerId, String gameId) throws Exception {
        PrivateKey privateKey = loadPrivateKey(KEYS_DIR + platformId + PRIVATE_KEY_SUFFIX);

        Instant now = Instant.now();
        Instant expiry = now.plus(TOKEN_EXPIRY_SECONDS, ChronoUnit.SECONDS);

        return Jwt.claims()
                .issuer(ISSUER_PREFIX + platformId)
                .subject(playerId)
                .issuedAt(now)
                .expiresAt(expiry)
                .claim(CLAIM_PLATFORM_ID, platformId)
                .claim(CLAIM_GAME_ID, gameId)
                .claim(CLAIM_SESSION_ID, UUID.randomUUID().toString())
                .sign(privateKey);
    }

    public String generateExpiredToken(String platformId, String playerId, String gameId) throws Exception {
        PrivateKey privateKey = loadPrivateKey(KEYS_DIR + platformId + PRIVATE_KEY_SUFFIX);

        Instant now = Instant.now();
        Instant expiry = now.minus(1, ChronoUnit.HOURS);

        return Jwt.claims()
                .issuer(ISSUER_PREFIX + platformId)
                .subject(playerId)
                .issuedAt(now.minus(2, ChronoUnit.HOURS))
                .expiresAt(expiry)
                .claim(CLAIM_PLATFORM_ID, platformId)
                .claim(CLAIM_GAME_ID, gameId)
                .claim(CLAIM_SESSION_ID, UUID.randomUUID().toString())
                .sign(privateKey);
    }

    public PlayerSession validateToken(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("No authentication token provided");
        }

        try {
            JwtConsumer preValidator = new JwtConsumerBuilder()
                    .setSkipSignatureVerification() // skipped to retrieve platformId to get correct public key for token verification
                    .setSkipAllValidators()
                    .build();

            JwtClaims preliminaryClaims = preValidator.processToClaims(token);
            String platformId = preliminaryClaims.getStringClaimValue(CLAIM_PLATFORM_ID);

            if (platformId == null) {
                throw new UnauthorizedException("Token missing platformId claim");
            }

            PublicKey publicKey = platformRegistry.getPublicKey(platformId); //platform-specific public key

            JwtConsumer validator = new JwtConsumerBuilder()
                    .setVerificationKey(publicKey)
                    .setRequireExpirationTime()
                    .setRequireIssuedAt()
                    .setRequireSubject()
                    .build();

            JwtClaims claims = validator.processToClaims(token);

            String playerId = claims.getStringClaimValue(CLAIM_SUBJECT);
            String gameId = claims.getStringClaimValue(CLAIM_GAME_ID);
            String sessionId = claims.getStringClaimValue(CLAIM_SESSION_ID);
            long expiresAtEpoch = claims.getExpirationTime().getValueInMillis();

            if (playerId == null || gameId == null) {
                throw new UnauthorizedException("Token missing required claims");
            }

            return new PlayerSession(sessionId, playerId, platformId, gameId, expiresAtEpoch);

        } catch (UnauthorizedException e) {
            throw e;
        } catch (InvalidJwtException e) {
            String message = e.getMessage();
            if (message != null && message.contains(ERROR_MSG_EXPIRED)) {
                throw new UnauthorizedException("Token has expired");
            }
            throw new UnauthorizedException("Invalid token: " + message);
        } catch (Exception e) {
            throw new UnauthorizedException("Invalid token: " + e.getMessage());
        }
    }

    private PrivateKey loadPrivateKey(String resourcePath) throws Exception {
        String pemContent = loadResource(resourcePath);
        String base64Key = pemContent
                .replace(PEM_RSA_PRIVATE_KEY_BEGIN, "")
                .replace(PEM_PRIVATE_KEY_BEGIN, "")
                .replace(PEM_RSA_PRIVATE_KEY_END, "")
                .replace(PEM_PRIVATE_KEY_END, "")
                .replaceAll("\\s+", "");

        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM_RSA);
        return keyFactory.generatePrivate(keySpec);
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
