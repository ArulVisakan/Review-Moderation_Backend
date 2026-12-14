package com.reviewmoderation.mapper;

import com.reviewmoderation.dto.review.DecisionResponseDto;
import com.reviewmoderation.dto.review.HistoryEntryResponseDto;
import com.reviewmoderation.dto.review.ReviewActorDto;
import com.reviewmoderation.dto.review.ReviewResponseDto;
import com.reviewmoderation.dto.user.UserResponseDto;
import com.reviewmoderation.model.Review;
import com.reviewmoderation.model.User;
import java.util.List;

/** Converts MongoDB entities to safe API DTOs without exposing password hashes. */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static UserResponseDto user(User u) {
        return new UserResponseDto(
                u.getId(),
                u.getName(),
                u.getEmail(),
                u.getRole(),
                Boolean.TRUE.equals(u.getActive()),
                u.getLastLoginAt(),
                u.getCreatedAt());
    }

    public static ReviewResponseDto review(Review r) {
        List<HistoryEntryResponseDto> history = r.getHistory() == null
                ? List.of()
                : r.getHistory().stream()
                        .map(h -> new HistoryEntryResponseDto(
                                h.getAction(),
                                h.getFromStatus(),
                                h.getToStatus(),
                                actor(h.getPerformedBy()),
                                h.getRemarks(),
                                h.getAt()))
                        .toList();

        DecisionResponseDto decision = r.getDecision() == null
                ? null
                : new DecisionResponseDto(
                        r.getDecision().getOutcome(),
                        actor(r.getDecision().getBy()),
                        r.getDecision().getReason(),
                        r.getDecision().getAt());

        return new ReviewResponseDto(
                r.getId(),
                r.getReviewNo(),
                r.getTargetName(),
                r.getTitle(),
                r.getContent(),
                r.getRating(),
                r.getCategory(),
                r.getStatus(),
                actor(r.getCreatedBy()),
                actor(r.getAssignedModerator()),
                r.getSubmittedAt(),
                r.getFlaggedAt(),
                r.getFlagReason(),
                decision,
                r.getArchived(),
                r.getArchivedAt(),
                r.getDeleted(),
                r.getDeletedAt(),
                history,
                r.getCreatedAt(),
                r.getUpdatedAt(),
                r.getVersion());
    }

    private static ReviewActorDto actor(Review.UserSnapshot s) {
        return s == null ? null : new ReviewActorDto(s.getUserId(), s.getName(), null);
    }

    private static ReviewActorDto actor(Review.DecisionActor a) {
        return a == null ? null : new ReviewActorDto(a.getUserId(), a.getName(), a.getRole());
    }
}
