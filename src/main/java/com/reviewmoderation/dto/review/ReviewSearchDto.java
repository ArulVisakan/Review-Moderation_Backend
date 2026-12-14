package com.reviewmoderation.dto.review;

import com.reviewmoderation.model.enums.ReviewCategory;
import com.reviewmoderation.model.enums.ReviewStatus;

/** Optional query filters for GET /api/reviews. */
public record ReviewSearchDto(
        ReviewStatus status,
        ReviewCategory category,
        Integer rating,
        String createdByUserId,
        String assignedModeratorId,
        Boolean archived,
        String query,
        Integer page,
        Integer size) {
}
