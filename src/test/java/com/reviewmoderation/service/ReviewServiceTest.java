package com.reviewmoderation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.reviewmoderation.dto.review.CreateReviewDto;
import com.reviewmoderation.dto.review.FlagReviewDto;
import com.reviewmoderation.dto.review.ModerationDecisionDto;
import com.reviewmoderation.dto.review.ReviewResponseDto;
import com.reviewmoderation.exception.BadRequestException;
import com.reviewmoderation.exception.ForbiddenException;
import com.reviewmoderation.model.Review;
import com.reviewmoderation.model.User;
import com.reviewmoderation.model.UserRole;
import com.reviewmoderation.model.enums.DecisionOutcome;
import com.reviewmoderation.model.enums.ReviewCategory;
import com.reviewmoderation.model.enums.ReviewStatus;
import com.reviewmoderation.repository.ReviewRepository;
import com.reviewmoderation.repository.UserRepository;
import com.reviewmoderation.security.UserPrincipal;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private UserRepository userRepository;

    private ReviewService reviewService;
    private User regularUser;
    private User otherUser;
    private User moderator;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewService(reviewRepository, userRepository, new ReviewNumberService());

        regularUser = new User("Asha", "asha@test.com", "hash", UserRole.USER);
        regularUser.setId("507f1f77bcf86cd799439011");

        otherUser = new User("Ravi", "ravi@test.com", "hash", UserRole.USER);
        otherUser.setId("507f1f77bcf86cd799439012");

        moderator = new User("Priya", "mod@test.com", "hash", UserRole.MODERATOR);
        moderator.setId("507f1f77bcf86cd799439013");
    }

    @Test
    void fullReviewModerationLifecycleWorks() {
        when(userRepository.findById(regularUser.getId())).thenReturn(Optional.of(regularUser));
        when(userRepository.findById(moderator.getId())).thenReturn(Optional.of(moderator));
        AtomicReference<Review> savedRef = new AtomicReference<>();
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            if (r.getId() == null) {
                r.setId("rev-1");
            }
            savedRef.set(r);
            return r;
        });

        ReviewResponseDto created = reviewService.create(
                new CreateReviewDto("Headphones", "Great sound", "Very clear audio quality.", 5, ReviewCategory.PRODUCT),
                new UserPrincipal(regularUser));
        assertEquals(ReviewStatus.DRAFT, created.status());
        assertTrue(created.reviewNo().startsWith("REV-"));

        when(reviewRepository.findById("rev-1")).thenAnswer(inv -> Optional.of(savedRef.get()));

        ReviewResponseDto submitted = reviewService.submit("rev-1", new UserPrincipal(regularUser));
        assertEquals(ReviewStatus.PENDING, submitted.status());
        assertNotNull(submitted.submittedAt());

        ReviewResponseDto flagged = reviewService.flag(
                "rev-1", new FlagReviewDto("Needs verification"), new UserPrincipal(moderator));
        assertEquals(ReviewStatus.FLAGGED, flagged.status());

        ReviewResponseDto approved = reviewService.decide(
                "rev-1", new ModerationDecisionDto("Verified purchase"), new UserPrincipal(moderator), true);
        assertEquals(ReviewStatus.APPROVED, approved.status());
        assertEquals(DecisionOutcome.APPROVED, approved.decision().outcome());

        ReviewResponseDto archived = reviewService.archive("rev-1", new UserPrincipal(moderator));
        assertTrue(archived.archived());
        assertEquals(5, archived.history().size());
    }

    @Test
    void nonCreatorCannotSubmitAnotherUsersDraft() {
        when(userRepository.findById(otherUser.getId())).thenReturn(Optional.of(otherUser));
        Review draft = new Review();
        draft.setId("rev-2");
        draft.setStatus(ReviewStatus.DRAFT);
        draft.setCreatedBy(new Review.UserSnapshot(regularUser.getId(), regularUser.getName()));
        when(reviewRepository.findById("rev-2")).thenReturn(Optional.of(draft));

        assertThrows(ForbiddenException.class,
                () -> reviewService.submit("rev-2", new UserPrincipal(otherUser)));
    }

    @Test
    void rejectRequiresReason() {
        when(userRepository.findById(moderator.getId())).thenReturn(Optional.of(moderator));
        Review pending = new Review();
        pending.setId("rev-3");
        pending.setStatus(ReviewStatus.PENDING);
        when(reviewRepository.findById("rev-3")).thenReturn(Optional.of(pending));

        assertThrows(BadRequestException.class,
                () -> reviewService.decide("rev-3", new ModerationDecisionDto("  "), new UserPrincipal(moderator), false));
    }
}
