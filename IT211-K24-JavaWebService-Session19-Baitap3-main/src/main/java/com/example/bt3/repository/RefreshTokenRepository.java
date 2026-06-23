package com.example.bt3.repository;

import com.example.bt3.model.RefreshToken;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository {
    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findByTokenValue(String tokenValue);

    List<RefreshToken> findByUserId(String userId);

    List<RefreshToken> findByUserIdAndDeviceId(String userId, String deviceId);

    long deleteByUserIdAndDeviceId(String userId, String deviceId);

    long deleteByUserId(String userId);

    long deleteExpiredTokens(Instant now);
}
