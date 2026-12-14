package com.reviewmoderation.dto.review;

import com.reviewmoderation.model.enums.ModerationAction;
import com.reviewmoderation.model.enums.ReviewStatus;
import java.time.Instant;

public record HistoryEntryResponseDto(
        ModerationAction action,
        ReviewStatus fromStatus,
        ReviewStatus toStatus,
        ReviewActorDto performedBy,
        String remarks,
        Instant at) {
}
