package com.example.bt3.controller;

import com.example.bt3.dto.LoginRequest;
import com.example.bt3.dto.LogoutAllDevicesRequest;
import com.example.bt3.dto.LogoutRequest;
import com.example.bt3.dto.MessageResponse;
import com.example.bt3.dto.RefreshTokenResponse;
import com.example.bt3.dto.RefreshTokenView;
import com.example.bt3.model.RefreshToken;
import com.example.bt3.service.RefreshTokenService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final RefreshTokenService refreshTokenService;

    public AuthController(RefreshTokenService refreshTokenService) {
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.CREATED)
    public RefreshTokenResponse login(@Valid @RequestBody LoginRequest request) {
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(request.userId(), request.deviceId());
        return new RefreshTokenResponse(
                "Đăng nhập thành công, refresh token đã được gắn với thiết bị hiện tại.",
                refreshToken.getUserId(),
                refreshToken.getDeviceId(),
                refreshToken.getTokenValue(),
                refreshToken.getExpiryAt()
        );
    }

    @PostMapping("/logout")
    public MessageResponse logout(@Valid @RequestBody LogoutRequest request) {
        long affected = refreshTokenService.logoutCurrentDevice(request.userId(), request.deviceId());
        return new MessageResponse("Đã vô hiệu hóa refresh token của phiên hiện tại.", affected);
    }

    @PostMapping("/logoutAllDevices")
    public MessageResponse logoutAllDevices(@Valid @RequestBody LogoutAllDevicesRequest request) {
        long affected = refreshTokenService.logoutAllDevices(request.userId());
        return new MessageResponse("Đã vô hiệu hóa tất cả refresh token trên mọi thiết bị.", affected);
    }

    @GetMapping("/sessions/{userId}")
    public List<RefreshTokenView> sessions(@PathVariable String userId) {
        return refreshTokenService.getActiveSessions(userId);
    }

    @PostMapping("/cleanup-expired")
    public MessageResponse cleanupExpiredTokens() {
        long affected = refreshTokenService.cleanupExpiredTokens();
        return new MessageResponse("Đã dọn refresh token hết hạn.", affected);
    }

    @GetMapping("/cleanup-plan")
    public String cleanupPlan() {
        return refreshTokenService.getCleanupPlan();
    }
}
