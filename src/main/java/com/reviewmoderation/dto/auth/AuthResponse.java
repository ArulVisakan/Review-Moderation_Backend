package com.reviewmoderation.dto.auth;

import com.reviewmoderation.dto.user.UserResponseDto;

/** Returned by register, login, and refresh endpoints. */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long accessTokenExpiresInSeconds,
        UserResponseDto user) {
}
