package com.reviewmoderation.controller;

import com.reviewmoderation.dto.common.ApiResponse;
import com.reviewmoderation.dto.common.PageResponseDto;
import com.reviewmoderation.dto.review.CreateReviewDto;
import com.reviewmoderation.dto.review.FlagReviewDto;
import com.reviewmoderation.dto.review.ReviewResponseDto;
import com.reviewmoderation.dto.review.ReviewSearchDto;
import com.reviewmoderation.dto.review.UpdateReviewDto;
import com.reviewmoderation.model.enums.ReviewCategory;
import com.reviewmoderation.model.enums.ReviewStatus;
import com.reviewmoderation.security.UserPrincipal;
import com.reviewmoderation.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/public")
    public ApiResponse<PageResponseDto<ReviewResponseDto>> publicReviews(
            @RequestParam(required = false) ReviewCategory category,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return ApiResponse.success("Approved reviews fetched",
                reviewService.publicReviews(category, rating, query, page, size));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponseDto>> create(
            @Valid @RequestBody CreateReviewDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Review created", reviewService.create(dto, principal)));
    }

    @GetMapping
    public ApiResponse<PageResponseDto<ReviewResponseDto>> search(
            @RequestParam(required = false) ReviewStatus status,
            @RequestParam(required = false) ReviewCategory category,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) String createdByUserId,
            @RequestParam(required = false) String assignedModeratorId,
            @RequestParam(required = false) Boolean archived,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @AuthenticationPrincipal UserPrincipal principal) {
        ReviewSearchDto filter = new ReviewSearchDto(
                status, category, rating, createdByUserId, assignedModeratorId, archived, query, page, size);
        return ApiResponse.success("Reviews fetched", reviewService.search(filter, principal));
    }

    @GetMapping("/my")
    public ApiResponse<PageResponseDto<ReviewResponseDto>> myReviews(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("My reviews fetched",
                reviewService.byUser(principal.getId(), principal, page, size));
    }

    @GetMapping("/by-user/{userId}")
    public ApiResponse<PageResponseDto<ReviewResponseDto>> byUser(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("User reviews fetched",
                reviewService.byUser(userId, principal, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<ReviewResponseDto> get(
            @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("Review fetched", reviewService.getDto(id, principal));
    }

    @PutMapping("/{id}")
    public ApiResponse<ReviewResponseDto> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateReviewDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("Review updated", reviewService.update(id, dto, principal));
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<ReviewResponseDto> submit(
            @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("Review submitted for moderation", reviewService.submit(id, principal));
    }

    @PostMapping("/{id}/flag")
    public ApiResponse<ReviewResponseDto> flag(
            @PathVariable String id,
            @Valid @RequestBody FlagReviewDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("Review flagged for moderation", reviewService.flag(id, dto, principal));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(
            @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        reviewService.softDelete(id, principal);
        return ApiResponse.success("Review soft-deleted", id);
    }
}
