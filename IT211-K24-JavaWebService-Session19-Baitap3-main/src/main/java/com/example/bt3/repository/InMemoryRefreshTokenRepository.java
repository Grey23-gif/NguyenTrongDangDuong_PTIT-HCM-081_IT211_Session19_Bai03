package com.example.bt3.repository;

import com.example.bt3.model.RefreshToken;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryRefreshTokenRepository implements RefreshTokenRepository {
    private final ConcurrentHashMap<String, RefreshToken> tokens = new ConcurrentHashMap<>();

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        tokens.put(refreshToken.getId(), refreshToken);
        return refreshToken;
    }

    @Override
    public Optional<RefreshToken> findByTokenValue(String tokenValue) {
        return tokens.values().stream()
                .filter(token -> token.getTokenValue().equals(tokenValue))
                .findFirst();
    }

    @Override
    public List<RefreshToken> findByUserId(String userId) {
        return tokens.values().stream()
                .filter(token -> token.getUserId().equals(userId))
                .sorted((left, right) -> left.getCreatedAt().compareTo(right.getCreatedAt()))
                .toList();
    }

    @Override
    public List<RefreshToken> findByUserIdAndDeviceId(String userId, String deviceId) {
        return tokens.values().stream()
                .filter(token -> token.getUserId().equals(userId) && token.getDeviceId().equals(deviceId))
                .toList();
    }

    @Override
    public long deleteByUserIdAndDeviceId(String userId, String deviceId) {
        List<String> idsToDelete = new ArrayList<>();
        tokens.forEach((id, token) -> {
            if (token.getUserId().equals(userId) && token.getDeviceId().equals(deviceId)) {
                idsToDelete.add(id);
            }
        });
        idsToDelete.forEach(tokens::remove);
        return idsToDelete.size();
    }

    @Override
    public long deleteByUserId(String userId) {
        List<String> idsToDelete = new ArrayList<>();
        tokens.forEach((id, token) -> {
            if (token.getUserId().equals(userId)) {
                idsToDelete.add(id);
            }
        });
        idsToDelete.forEach(tokens::remove);
        return idsToDelete.size();
    }

    @Override
    public long deleteExpiredTokens(Instant now) {
        List<String> idsToDelete = new ArrayList<>();
        tokens.forEach((id, token) -> {
            if (token.isExpired(now)) {
                idsToDelete.add(id);
            }
        });
        idsToDelete.forEach(tokens::remove);
        return idsToDelete.size();
    }
}
