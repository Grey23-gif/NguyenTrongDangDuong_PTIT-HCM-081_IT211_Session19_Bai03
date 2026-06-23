package com.example.bt3.service;

import com.example.bt3.dto.RefreshTokenView;
import com.example.bt3.model.RefreshToken;
import com.example.bt3.repository.RefreshTokenRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {
    private static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(7);

    private final RefreshTokenRepository refreshTokenRepository;
    private final Clock clock;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this(refreshTokenRepository, Clock.systemUTC());
    }

    RefreshTokenService(RefreshTokenRepository refreshTokenRepository, Clock clock) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.clock = clock;
    }

    public RefreshToken createRefreshToken(String userId, String deviceId) {
        Instant now = clock.instant();
        String resolvedDeviceId = (deviceId == null || deviceId.isBlank()) ? UUID.randomUUID().toString() : deviceId;
        RefreshToken refreshToken = new RefreshToken(
                UUID.randomUUID().toString(),
                UUID.randomUUID().toString(),
                userId,
                resolvedDeviceId,
                now.plus(REFRESH_TOKEN_TTL),
                now
        );
        return refreshTokenRepository.save(refreshToken);
    }

    public List<RefreshTokenView> getActiveSessions(String userId) {
        Instant now = clock.instant();
        return refreshTokenRepository.findByUserId(userId).stream()
                .filter(token -> !token.isExpired(now))
                .map(token -> new RefreshTokenView(
                        token.getId(),
                        token.getTokenValue(),
                        token.getUserId(),
                        token.getDeviceId(),
                        token.getCreatedAt(),
                        token.getExpiryAt()))
                .toList();
    }

    @Transactional
    public long logoutCurrentDevice(String userId, String deviceId) {
        return refreshTokenRepository.deleteByUserIdAndDeviceId(userId, deviceId);
    }

    @Transactional
    public long logoutAllDevices(String userId) {
        return refreshTokenRepository.deleteByUserId(userId);
    }

    @Transactional
    public long cleanupExpiredTokens() {
        long deleted = refreshTokenRepository.deleteExpiredTokens(clock.instant());
        System.out.println("Đã dọn " + deleted + " refresh token hết hạn khỏi kho lưu trữ tạm.");
        return deleted;
    }

    public String getCleanupPlan() {
        return """
                1. Tạo phương thức cleanupExpiredTokens() trong service.
                2. Dùng @Scheduled để gọi định kỳ, ví dụ mỗi 30 phút hoặc 1 giờ.
                3. Bọc thao tác xóa bằng @Transactional để đảm bảo toàn vẹn dữ liệu.
                4. Ghi log số lượng token đã dọn để đội vận hành theo dõi.
                """;
    }
}
