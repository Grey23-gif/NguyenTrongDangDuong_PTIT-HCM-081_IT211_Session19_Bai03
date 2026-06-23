package com.example.bt3.dto;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(
        @NotBlank(message = "userId không được để trống.") String userId,
        @NotBlank(message = "deviceId không được để trống.") String deviceId
) {
}
