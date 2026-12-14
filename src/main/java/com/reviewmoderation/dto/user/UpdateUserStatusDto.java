package com.reviewmoderation.dto.user;

import jakarta.validation.constraints.NotNull;

/** Body of PATCH /api/users/{id}/active. */
public record UpdateUserStatusDto(
        @NotNull(message = "Active status is required")
        Boolean active) {
}
