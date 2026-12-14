package com.reviewmoderation.dto.review;

import jakarta.validation.constraints.Size;

/** Optional body of moderation approve/reject endpoints. */
public record ModerationDecisionDto(
        @Size(max = 1000, message = "Reason must not exceed 1000 characters")
        String reason) {
}
