package com.gameprovider.model;

public class PlayerSession {
    private String sessionId;
    private String playerId;
    private String platformId;
    private String gameId;
    private Long expiresAt;

    public PlayerSession() {
    }

    public PlayerSession(String sessionId, String playerId, String platformId, String gameId, Long expiresAt) {
        this.sessionId = sessionId;
        this.playerId = playerId;
        this.platformId = platformId;
        this.gameId = gameId;
        this.expiresAt = expiresAt;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public String getPlatformId() {
        return platformId;
    }

    public void setPlatformId(String platformId) {
        this.platformId = platformId;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public Long getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Long expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiresAt;
    }
}
