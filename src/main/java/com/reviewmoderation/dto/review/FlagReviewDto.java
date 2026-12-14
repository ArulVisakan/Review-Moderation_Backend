package com.reviewmoderation.dto.review;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of POST /api/reviews/{id}/flag. */
public record FlagReviewDto(
        @NotBlank(message = "Flag reason is required")
        @Size(max = 1000, message = "Flag reason must not exceed 1000 characters")
        String reason) {
}
