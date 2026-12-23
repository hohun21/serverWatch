package com.serverwatch.backend.domain.auth.dto;

public record LoginResponse(

        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn
) {
}
