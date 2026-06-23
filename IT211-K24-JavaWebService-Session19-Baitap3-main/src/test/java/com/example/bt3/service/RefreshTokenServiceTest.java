package com.example.bt3.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.bt3.model.RefreshToken;
import com.example.bt3.repository.InMemoryRefreshTokenRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class RefreshTokenServiceTest {

    @Test
    void logoutTheoDeviceChiXoaDungPhienHienTai() {
        InMemoryRefreshTokenRepository repository = new InMemoryRefreshTokenRepository();
        RefreshTokenService service = new RefreshTokenService(repository, Clock.fixed(Instant.parse("2026-06-23T00:00:00Z"), ZoneOffset.UTC));

        service.createRefreshToken("u1", "mobile");
        service.createRefreshToken("u1", "tablet");

        long deleted = service.logoutCurrentDevice("u1", "mobile");

        assertEquals(1, deleted);
        assertEquals(1, service.getActiveSessions("u1").size());
        assertEquals("tablet", service.getActiveSessions("u1").get(0).deviceId());
    }

    @Test
    void logoutAllDevicesPhaiXoaToanBoPhienCuaNguoiDung() {
        InMemoryRefreshTokenRepository repository = new InMemoryRefreshTokenRepository();
        RefreshTokenService service = new RefreshTokenService(repository, Clock.systemUTC());

        service.createRefreshToken("u1", "mobile");
        service.createRefreshToken("u1", "tablet");
        service.createRefreshToken("u2", "laptop");

        long deleted = service.logoutAllDevices("u1");

        assertEquals(2, deleted);
        assertEquals(0, service.getActiveSessions("u1").size());
        assertEquals(1, service.getActiveSessions("u2").size());
    }

    @Test
    void cleanupExpiredTokensPhaiXoaDungTokenHetHan() {
        InMemoryRefreshTokenRepository repository = new InMemoryRefreshTokenRepository();
        RefreshTokenService service = new RefreshTokenService(repository, Clock.fixed(Instant.parse("2026-06-23T01:00:00Z"), ZoneOffset.UTC));

        repository.save(new RefreshToken(
                "expired-id",
                "expired-token",
                "u1",
                "mobile",
                Instant.parse("2026-06-23T00:30:00Z"),
                Instant.parse("2026-06-23T00:00:00Z")));
        repository.save(new RefreshToken(
                "active-id",
                "active-token",
                "u1",
                "tablet",
                Instant.parse("2026-06-23T02:00:00Z"),
                Instant.parse("2026-06-23T00:00:00Z")));

        long deleted = service.cleanupExpiredTokens();

        assertEquals(1, deleted);
        assertEquals(1, service.getActiveSessions("u1").size());
    }
}
