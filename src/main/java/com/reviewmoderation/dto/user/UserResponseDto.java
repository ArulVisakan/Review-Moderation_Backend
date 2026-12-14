package com.reviewmoderation.dto.user;

import com.reviewmoderation.model.UserRole;
import java.time.Instant;

/** Safe user view — password hash is never exposed. */
public record UserResponseDto(
        String id,
        String name,
        String email,
        UserRole role,
        boolean active,
        Instant lastLoginAt,
        Instant createdAt) {
}
