package com.example.bt3.dto;

public record MessageResponse(
        String message,
        long affectedTokens
) {
}
