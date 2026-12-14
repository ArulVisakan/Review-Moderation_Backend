package com.reviewmoderation.service;

import com.reviewmoderation.dto.common.PageResponseDto;
import com.reviewmoderation.dto.review.CreateReviewDto;
import com.reviewmoderation.dto.review.FlagReviewDto;
import com.reviewmoderation.dto.review.ModerationDashboardDto;
import com.reviewmoderation.dto.review.ModerationDecisionDto;
import com.reviewmoderation.dto.review.ReviewResponseDto;
import com.reviewmoderation.dto.review.ReviewSearchDto;
import com.reviewmoderation.dto.review.UpdateReviewDto;
import com.reviewmoderation.exception.BadRequestException;
import com.reviewmoderation.exception.ForbiddenException;
import com.reviewmoderation.exception.ResourceNotFoundException;
import com.reviewmoderation.mapper.DtoMapper;
import com.reviewmoderation.model.Review;
import com.reviewmoderation.model.User;
import com.reviewmoderation.model.UserRole;
import com.reviewmoderation.model.enums.ActorRole;
import com.reviewmoderation.model.enums.DecisionOutcome;
import com.reviewmoderation.model.enums.ModerationAction;
import com.reviewmoderation.model.enums.ReviewCategory;
import com.reviewmoderation.model.enums.ReviewStatus;
import com.reviewmoderation.repository.ReviewRepository;
import com.reviewmoderation.repository.UserRepository;
import com.reviewmoderation.security.UserPrincipal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;

/**
 * Core review submission and moderation workflow.
 * Lifecycle: DRAFT -> PENDING -> (FLAGGED) -> APPROVED / REJECTED -> archived.
 */
@Service
public class ReviewService {

    private final ReviewRepository reviews;
    private final UserRepository users;
    private final ReviewNumberService reviewNumbers;

    public ReviewService(ReviewRepository reviews, UserRepository users, ReviewNumberService reviewNumbers) {
        this.reviews = reviews;
        this.users = users;
        this.reviewNumbers = reviewNumbers;
    }

    public ReviewResponseDto create(CreateReviewDto dto, UserPrincipal principal) {
        User user = activeUser(principal.getId());
        Instant now = Instant.now();

        Review r = new Review();
        r.setReviewNo(reviewNumbers.next());
        r.setTargetName(dto.targetName().trim());
        r.setTitle(dto.title().trim());
        r.setContent(dto.content().trim());
        r.setRating(dto.rating());
        r.setCategory(dto.category());
        r.setStatus(ReviewStatus.DRAFT);
        r.setCreatedBy(new Review.UserSnapshot(user.getId(), user.getName()));
        r.setHistory(new ArrayList<>());
        r.setCreatedAt(now);
        r.setUpdatedAt(now);
        addHistory(r, ModerationAction.CREATED, null, user, null);
        return DtoMapper.review(reviews.save(r));
    }

    public ReviewResponseDto update(String id, UpdateReviewDto dto, UserPrincipal principal) {
        User user = activeUser(principal.getId());
        Review r = find(id);
        requireCreator(r, user, "Only the creator can update this review");
        requireStatus(r, "Only DRAFT reviews can be updated", ReviewStatus.DRAFT);

        r.setTargetName(dto.targetName().trim());
        r.setTitle(dto.title().trim());
        r.setContent(dto.content().trim());
        r.setRating(dto.rating());
        r.setCategory(dto.category());
        addHistory(r, ModerationAction.UPDATED, r.getStatus(), user, null);
        return DtoMapper.review(reviews.save(r));
    }

    public ReviewResponseDto submit(String id, UserPrincipal principal) {
        User user = activeUser(principal.getId());
        Review r = find(id);
        requireCreator(r, user, "Only the creator can submit this review");
        requireStatus(r, "Only DRAFT reviews can be submitted", ReviewStatus.DRAFT);

        ReviewStatus old = r.getStatus();
        r.setStatus(ReviewStatus.PENDING);
        r.setSubmittedAt(Instant.now());
        addHistory(r, ModerationAction.SUBMITTED, old, user, null);
        return DtoMapper.review(reviews.save(r));
    }

    public ReviewResponseDto flag(String id, FlagReviewDto dto, UserPrincipal principal) {
        User user = activeUser(principal.getId());
        Review r = find(id);
        requireStatus(r, "Only PENDING or APPROVED reviews can be flagged",
                ReviewStatus.PENDING, ReviewStatus.APPROVED);

        ReviewStatus old = r.getStatus();
        r.setStatus(ReviewStatus.FLAGGED);
        r.setFlaggedAt(Instant.now());
        r.setFlagReason(dto.reason().trim());
        addHistory(r, ModerationAction.FLAGGED, old, user, dto.reason().trim());
        return DtoMapper.review(reviews.save(r));
    }

    public ReviewResponseDto assign(String id, String moderatorId, UserPrincipal principal) {
        User caller = activeUser(principal.getId());
        requireModerator(caller);

        User assignee = activeUser(moderatorId);
        if (assignee.getRole() != UserRole.MODERATOR) {
            throw new BadRequestException("Assignee must have MODERATOR role");
        }

        Review r = find(id);
        r.setAssignedModerator(new Review.UserSnapshot(assignee.getId(), assignee.getName()));
        addHistory(r, ModerationAction.ASSIGNED, r.getStatus(), caller, "Assigned to " + assignee.getName());
        return DtoMapper.review(reviews.save(r));
    }

    public ReviewResponseDto decide(String id, ModerationDecisionDto dto, UserPrincipal principal, boolean approve) {
        User moderator = activeUser(principal.getId());
        requireModerator(moderator);

        Review r = find(id);
        requireStatus(r, "Only PENDING or FLAGGED reviews can be moderated",
                ReviewStatus.PENDING, ReviewStatus.FLAGGED);
        requireAssignedModeratorIfSet(r, moderator);

        String reason = dto == null || dto.reason() == null ? null : dto.reason().trim();
        if (!approve && (reason == null || reason.isBlank())) {
            throw new BadRequestException("Rejection reason is required");
        }

        DecisionOutcome outcome = approve ? DecisionOutcome.APPROVED : DecisionOutcome.REJECTED;
        ReviewStatus old = r.getStatus();
        r.setStatus(approve ? ReviewStatus.APPROVED : ReviewStatus.REJECTED);
        r.setDecision(new Review.ModerationDecision(outcome, actor(moderator), reason, Instant.now()));
        addHistory(r, approve ? ModerationAction.APPROVED : ModerationAction.REJECTED, old, moderator, reason);
        return DtoMapper.review(reviews.save(r));
    }

    public ReviewResponseDto archive(String id, UserPrincipal principal) {
        User moderator = activeUser(principal.getId());
        requireModerator(moderator);

        Review r = find(id);
        requireStatus(r, "Only APPROVED or REJECTED reviews can be archived",
                ReviewStatus.APPROVED, ReviewStatus.REJECTED);
        if (Boolean.TRUE.equals(r.getArchived())) {
            throw new BadRequestException("Review is already archived");
        }

        r.setArchived(true);
        r.setArchivedAt(Instant.now());
        addHistory(r, ModerationAction.ARCHIVED, r.getStatus(), moderator, null);
        return DtoMapper.review(reviews.save(r));
    }

    public void softDelete(String id, UserPrincipal principal) {
        User user = activeUser(principal.getId());
        Review r = find(id);

        if (user.getRole() != UserRole.MODERATOR) {
            requireCreator(r, user, "Only the creator or a moderator may delete this review");
            requireStatus(r, "Only DRAFT reviews can be deleted by the creator", ReviewStatus.DRAFT);
        }

        r.setDeleted(true);
        r.setDeletedAt(Instant.now());
        addHistory(r, ModerationAction.DELETED, r.getStatus(), user, "Soft deleted");
        reviews.save(r);
    }

    public ReviewResponseDto getDto(String id, UserPrincipal principal) {
        User user = activeUser(principal.getId());
        Review r = find(id);
        if (user.getRole() != UserRole.MODERATOR
                && !isCreator(r, user)
                && r.getStatus() != ReviewStatus.APPROVED) {
            throw new ForbiddenException("Cannot view another user's unapproved review");
        }
        return DtoMapper.review(r);
    }

    public PageResponseDto<ReviewResponseDto> search(ReviewSearchDto f, UserPrincipal principal) {
        User user = activeUser(principal.getId());

        Stream<Review> stream = reviews.findByDeletedFalseOrderByCreatedAtDesc().stream();

        if (user.getRole() != UserRole.MODERATOR) {
            stream = stream.filter(r -> isCreator(r, user));
        } else if (f.createdByUserId() != null && !f.createdByUserId().isBlank()) {
            stream = stream.filter(r -> r.getCreatedBy() != null
                    && f.createdByUserId().equals(r.getCreatedBy().getUserId()));
        }

        if (f.status() != null) {
            stream = stream.filter(r -> r.getStatus() == f.status());
        }
        if (f.category() != null) {
            stream = stream.filter(r -> r.getCategory() == f.category());
        }
        if (f.rating() != null) {
            stream = stream.filter(r -> Objects.equals(r.getRating(), f.rating()));
        }
        if (f.assignedModeratorId() != null && !f.assignedModeratorId().isBlank()) {
            stream = stream.filter(r -> r.getAssignedModerator() != null
                    && f.assignedModeratorId().equals(r.getAssignedModerator().getUserId()));
        }
        if (f.archived() != null) {
            stream = stream.filter(r -> Objects.equals(Boolean.TRUE.equals(r.getArchived()), f.archived()));
        }
        if (f.query() != null && !f.query().isBlank()) {
            String q = f.query().trim().toLowerCase(Locale.ROOT);
            stream = stream.filter(r -> containsIgnoreCase(r.getTitle(), q)
                    || containsIgnoreCase(r.getContent(), q)
                    || containsIgnoreCase(r.getTargetName(), q)
                    || containsIgnoreCase(r.getReviewNo(), q));
        }

        return toPage(stream, f.page(), f.size());
    }

    public PageResponseDto<ReviewResponseDto> byUser(
            String targetUserId, UserPrincipal principal, Integer page, Integer size) {
        User caller = activeUser(principal.getId());
        if (caller.getRole() != UserRole.MODERATOR && !caller.getId().equals(targetUserId)) {
            throw new ForbiddenException("Cannot view another user's reviews");
        }
        Stream<Review> stream = reviews.findByCreatedByUserIdAndDeletedFalseOrderByCreatedAtDesc(targetUserId).stream();
        return toPage(stream, page, size);
    }

    public PageResponseDto<ReviewResponseDto> publicReviews(
            ReviewCategory category, Integer rating, String query, Integer page, Integer size) {
        Stream<Review> stream = reviews.findByDeletedFalseOrderByCreatedAtDesc().stream()
                .filter(r -> r.getStatus() == ReviewStatus.APPROVED)
                .filter(r -> !Boolean.TRUE.equals(r.getArchived()));

        if (category != null) {
            stream = stream.filter(r -> r.getCategory() == category);
        }
        if (rating != null) {
            stream = stream.filter(r -> Objects.equals(r.getRating(), rating));
        }
        if (query != null && !query.isBlank()) {
            String q = query.trim().toLowerCase(Locale.ROOT);
            stream = stream.filter(r -> containsIgnoreCase(r.getTitle(), q)
                    || containsIgnoreCase(r.getContent(), q)
                    || containsIgnoreCase(r.getTargetName(), q));
        }
        return toPage(stream, page, size);
    }

    public PageResponseDto<ReviewResponseDto> moderationQueue(UserPrincipal principal, Integer page, Integer size) {
        User moderator = activeUser(principal.getId());
        requireModerator(moderator);

        Stream<Review> stream = reviews.findByDeletedFalseOrderByCreatedAtDesc().stream()
                .filter(r -> !Boolean.TRUE.equals(r.getArchived()))
                .filter(r -> r.getStatus() == ReviewStatus.PENDING || r.getStatus() == ReviewStatus.FLAGGED);
        return toPage(stream, page, size);
    }

    public ModerationDashboardDto dashboard(UserPrincipal principal) {
        User moderator = activeUser(principal.getId());
        requireModerator(moderator);

        return new ModerationDashboardDto(
                users.count(),
                users.countByActiveTrue(),
                users.countByRole(UserRole.MODERATOR),
                reviews.countByDeletedFalse(),
                reviews.countByStatusAndDeletedFalse(ReviewStatus.DRAFT),
                reviews.countByStatusAndDeletedFalse(ReviewStatus.PENDING),
                reviews.countByStatusAndDeletedFalse(ReviewStatus.FLAGGED),
                reviews.countByStatusAndDeletedFalse(ReviewStatus.APPROVED),
                reviews.countByStatusAndDeletedFalse(ReviewStatus.REJECTED),
                users.findTop5ByOrderByCreatedAtDesc().stream().map(DtoMapper::user).toList());
    }

    private PageResponseDto<ReviewResponseDto> toPage(Stream<Review> stream, Integer page, Integer size) {
        int p = page == null ? 0 : Math.max(0, page);
        int n = size == null ? 20 : Math.min(100, Math.max(1, size));

        List<Review> all = stream
                .sorted(Comparator.comparing(Review::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        int from = Math.min(p * n, all.size());
        int to = Math.min(from + n, all.size());
        List<ReviewResponseDto> content = all.subList(from, to).stream().map(DtoMapper::review).toList();
        int totalPages = (int) Math.ceil((double) all.size() / n);
        return new PageResponseDto<>(content, p, n, all.size(), totalPages, p >= Math.max(0, totalPages - 1));
    }

    private boolean containsIgnoreCase(String value, String q) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(q);
    }

    private User activeUser(String id) {
        User user = users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new ForbiddenException("User account is inactive");
        }
        return user;
    }

    private Review find(String id) {
        Review r = reviews.findById(id).orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        if (Boolean.TRUE.equals(r.getDeleted())) {
            throw new ResourceNotFoundException("Review not found");
        }
        return r;
    }

    private boolean isCreator(Review r, User user) {
        return r.getCreatedBy() != null && user.getId().equals(r.getCreatedBy().getUserId());
    }

    private void requireCreator(Review r, User user, String message) {
        if (!isCreator(r, user)) {
            throw new ForbiddenException(message);
        }
    }

    private void requireModerator(User user) {
        if (user.getRole() != UserRole.MODERATOR) {
            throw new ForbiddenException("MODERATOR role required");
        }
    }

    private void requireStatus(Review r, String message, ReviewStatus... allowed) {
        for (ReviewStatus status : allowed) {
            if (r.getStatus() == status) {
                return;
            }
        }
        throw new BadRequestException(message);
    }

    private void requireAssignedModeratorIfSet(Review r, User moderator) {
        if (r.getAssignedModerator() != null
                && !moderator.getId().equals(r.getAssignedModerator().getUserId())) {
            throw new ForbiddenException("Review is assigned to another moderator");
        }
    }

    private Review.DecisionActor actor(User user) {
        return new Review.DecisionActor(user.getId(), user.getName(), ActorRole.from(user.getRole()));
    }

    private void addHistory(Review r, ModerationAction action, ReviewStatus from, User user, String remarks) {
        if (r.getHistory() == null) {
            r.setHistory(new ArrayList<>());
        }
        r.getHistory().add(new Review.HistoryEntry(
                action, from, r.getStatus(), actor(user), remarks, Instant.now()));
        r.setUpdatedAt(Instant.now());
        r.setVersion(Objects.requireNonNullElse(r.getVersion(), 0L) + 1);
    }
}
