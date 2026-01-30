package com.gameprovider.model;

import java.security.PublicKey;
import java.util.Set;

public class PlatformConfig {
    private String platformId;
    private String name;
    private PublicKey publicKey;
    private Set<String> allowedGameIds;

    public PlatformConfig(String platformId, String name, PublicKey publicKey, Set<String> allowedGameIds) {
        this.platformId = platformId;
        this.name = name;
        this.publicKey = publicKey;
        this.allowedGameIds = allowedGameIds;
    }

    public String getPlatformId() {
        return platformId;
    }

    public void setPlatformId(String platformId) {
        this.platformId = platformId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PublicKey getPublicKey() {
        return publicKey;
    }

    public void setPublicKey(PublicKey publicKey) {
        this.publicKey = publicKey;
    }

    public Set<String> getAllowedGameIds() {
        return allowedGameIds;
    }

    public void setAllowedGameIds(Set<String> allowedGameIds) {
        this.allowedGameIds = allowedGameIds;
    }
}
