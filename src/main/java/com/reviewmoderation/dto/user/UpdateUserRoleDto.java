package com.reviewmoderation.dto.user;

import com.reviewmoderation.model.UserRole;
import jakarta.validation.constraints.NotNull;

/** Body of PUT /api/users/{id}/role. */
public record UpdateUserRoleDto(
        @NotNull(message = "Role is required")
        UserRole role) {
}
