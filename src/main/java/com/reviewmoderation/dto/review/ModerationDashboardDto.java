package com.reviewmoderation.dto.review;

import com.reviewmoderation.dto.user.UserResponseDto;
import java.util.List;

/** Summary metrics for GET /api/moderation/dashboard. */
public record ModerationDashboardDto(
        long totalUsers,
        long activeUsers,
        long moderatorCount,
        long totalReviews,
        long draftCount,
        long pendingCount,
        long flaggedCount,
        long approvedCount,
        long rejectedCount,
        List<UserResponseDto> recentUsers) {
}
