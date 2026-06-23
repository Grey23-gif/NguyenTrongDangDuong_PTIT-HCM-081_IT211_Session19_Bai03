package com.example.bt3.dto;

import java.time.Instant;

public record RefreshTokenView(
        String tokenId,
        String tokenValue,
        String userId,
        String deviceId,
        Instant createdAt,
        Instant expiresAt
) {
}
