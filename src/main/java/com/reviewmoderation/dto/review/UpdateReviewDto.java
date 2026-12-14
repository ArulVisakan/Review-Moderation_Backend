package com.reviewmoderation.dto.review;

import com.reviewmoderation.model.enums.ReviewCategory;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body of PUT /api/reviews/{id}. Only DRAFT reviews can be edited. */
public record UpdateReviewDto(
        @NotBlank(message = "Target name is required")
        @Size(max = 150, message = "Target name must not exceed 150 characters")
        String targetName,

        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @NotBlank(message = "Content is required")
        @Size(max = 4000, message = "Content must not exceed 4000 characters")
        String content,

        @NotNull(message = "Rating is required")
        @Min(value = 1, message = "Rating must be between 1 and 5")
        @Max(value = 5, message = "Rating must be between 1 and 5")
        Integer rating,

        @NotNull(message = "Category is required")
        ReviewCategory category) {
}
