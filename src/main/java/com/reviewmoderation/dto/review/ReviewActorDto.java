package com.reviewmoderation.dto.review;

import com.reviewmoderation.model.enums.ActorRole;

public record ReviewActorDto(
        String userId,
        String name,
        ActorRole role) {
}
