package com.example.bt3.dto;

import jakarta.validation.constraints.NotBlank;

public record LogoutAllDevicesRequest(
        @NotBlank(message = "userId không được để trống.") String userId
) {
}
