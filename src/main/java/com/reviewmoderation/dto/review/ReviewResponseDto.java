package com.reviewmoderation.dto.review;

import com.reviewmoderation.model.enums.ReviewCategory;
import com.reviewmoderation.model.enums.ReviewStatus;
import java.time.Instant;
import java.util.List;

/** Full review view returned by review and moderation endpoints. */
public record ReviewResponseDto(
        String id,
        String reviewNo,
        String targetName,
        String title,
        String content,
        Integer rating,
        ReviewCategory category,
        ReviewStatus status,
        ReviewActorDto createdBy,
        ReviewActorDto assignedModerator,
        Instant submittedAt,
        Instant flaggedAt,
        String flagReason,
        DecisionResponseDto decision,
        Boolean archived,
        Instant archivedAt,
        Boolean deleted,
        Instant deletedAt,
        List<HistoryEntryResponseDto> history,
        Instant createdAt,
        Instant updatedAt,
        Long version) {
}
