package com.gameprovider.model;

public class GameLaunchResponse {
    private String sessionId;
    private String gameUrl;
    private String playerId;
    private String message;

    public GameLaunchResponse() {
    }

    public GameLaunchResponse(String sessionId, String gameUrl, String playerId, String message) {
        this.sessionId = sessionId;
        this.gameUrl = gameUrl;
        this.playerId = playerId;
        this.message = message;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getGameUrl() {
        return gameUrl;
    }

    public void setGameUrl(String gameUrl) {
        this.gameUrl = gameUrl;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
