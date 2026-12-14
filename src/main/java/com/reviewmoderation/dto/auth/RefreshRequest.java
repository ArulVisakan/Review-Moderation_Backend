package com.reviewmoderation.dto.auth;

import jakarta.validation.constraints.NotBlank;

/** Body of POST /api/auth/refresh. */
public record RefreshRequest(
        @NotBlank(message = "Refresh token is required")
        String refreshToken) {
}
