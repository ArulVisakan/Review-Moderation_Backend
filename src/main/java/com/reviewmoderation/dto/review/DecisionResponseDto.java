package com.reviewmoderation.dto.review;

import com.reviewmoderation.model.enums.DecisionOutcome;
import java.time.Instant;

public record DecisionResponseDto(
        DecisionOutcome outcome,
        ReviewActorDto by,
        String reason,
        Instant at) {
}
