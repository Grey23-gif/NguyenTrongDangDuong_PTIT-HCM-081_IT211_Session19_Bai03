package com.example.bt3.model;

import java.time.Instant;

public class RefreshToken {
    private final String id;
    private final String tokenValue;
    private final String userId;
    private final String deviceId;
    private final Instant expiryAt;
    private final Instant createdAt;

    public RefreshToken(String id, String tokenValue, String userId, String deviceId, Instant expiryAt, Instant createdAt) {
        this.id = id;
        this.tokenValue = tokenValue;
        this.userId = userId;
        this.deviceId = deviceId;
        this.expiryAt = expiryAt;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getTokenValue() {
        return tokenValue;
    }

    public String getUserId() {
        return userId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public Instant getExpiryAt() {
        return expiryAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isExpired(Instant now) {
        return !expiryAt.isAfter(now);
    }
}
