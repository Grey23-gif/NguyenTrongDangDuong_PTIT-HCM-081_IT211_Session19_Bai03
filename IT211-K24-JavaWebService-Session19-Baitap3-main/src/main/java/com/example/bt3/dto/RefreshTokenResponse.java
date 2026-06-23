package com.example.bt3.dto;

import java.time.Instant;

public record RefreshTokenResponse(
        String message,
        String userId,
        String deviceId,
        String refreshToken,
        Instant expiresAt
) {
}
