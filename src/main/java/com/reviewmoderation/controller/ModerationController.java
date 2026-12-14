package com.reviewmoderation.controller;

import com.reviewmoderation.dto.common.ApiResponse;
import com.reviewmoderation.dto.common.PageResponseDto;
import com.reviewmoderation.dto.review.ModerationDashboardDto;
import com.reviewmoderation.dto.review.ModerationDecisionDto;
import com.reviewmoderation.dto.review.ReviewResponseDto;
import com.reviewmoderation.security.UserPrincipal;
import com.reviewmoderation.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/moderation")
@PreAuthorize("hasRole('MODERATOR')")
public class ModerationController {

    private final ReviewService reviewService;

    public ModerationController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<ModerationDashboardDto> dashboard(@AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("Moderation dashboard loaded", reviewService.dashboard(principal));
    }

    @GetMapping("/queue")
    public ApiResponse<PageResponseDto<ReviewResponseDto>> queue(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("Moderation queue fetched",
                reviewService.moderationQueue(principal, page, size));
    }

    @PatchMapping("/reviews/{id}/assign/{moderatorId}")
    public ApiResponse<ReviewResponseDto> assign(
            @PathVariable String id,
            @PathVariable String moderatorId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("Moderator assigned", reviewService.assign(id, moderatorId, principal));
    }

    @PostMapping("/reviews/{id}/approve")
    public ApiResponse<ReviewResponseDto> approve(
            @PathVariable String id,
            @Valid @RequestBody(required = false) ModerationDecisionDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("Review approved", reviewService.decide(id, dto, principal, true));
    }

    @PostMapping("/reviews/{id}/reject")
    public ApiResponse<ReviewResponseDto> reject(
            @PathVariable String id,
            @Valid @RequestBody ModerationDecisionDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("Review rejected", reviewService.decide(id, dto, principal, false));
    }

    @PostMapping("/reviews/{id}/archive")
    public ApiResponse<ReviewResponseDto> archive(
            @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success("Review archived", reviewService.archive(id, principal));
    }
}
