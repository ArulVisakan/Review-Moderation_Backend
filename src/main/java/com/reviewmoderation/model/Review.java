package com.reviewmoderation.model;

import com.reviewmoderation.model.enums.ActorRole;
import com.reviewmoderation.model.enums.DecisionOutcome;
import com.reviewmoderation.model.enums.ModerationAction;
import com.reviewmoderation.model.enums.ReviewCategory;
import com.reviewmoderation.model.enums.ReviewStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

/** Maps to the "reviews" collection with embedded decision and moderation history. */
@Document(collection = "reviews")
public class Review {

    @Id
    private String id;

    @Indexed(unique = true)
    private String reviewNo;

    private String targetName;
    private String title;
    private String content;
    private Integer rating;
    private ReviewCategory category;
    private ReviewStatus status;

    private UserSnapshot createdBy;
    private UserSnapshot assignedModerator;

    private Instant submittedAt;
    private Instant flaggedAt;
    private String flagReason;
    private ModerationDecision decision;

    private Boolean archived = false;
    private Instant archivedAt;
    private Boolean deleted = false;
    private Instant deletedAt;

    private List<HistoryEntry> history = new ArrayList<>();

    private Instant createdAt;
    private Instant updatedAt;
    private Long version = 0L;

    public Review() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getReviewNo() {
        return reviewNo;
    }

    public void setReviewNo(String reviewNo) {
        this.reviewNo = reviewNo;
    }

    public String getTargetName() {
        return targetName;
    }

    public void setTargetName(String targetName) {
        this.targetName = targetName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public ReviewCategory getCategory() {
        return category;
    }

    public void setCategory(ReviewCategory category) {
        this.category = category;
    }

    public ReviewStatus getStatus() {
        return status;
    }

    public void setStatus(ReviewStatus status) {
        this.status = status;
    }

    public UserSnapshot getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserSnapshot createdBy) {
        this.createdBy = createdBy;
    }

    public UserSnapshot getAssignedModerator() {
        return assignedModerator;
    }

    public void setAssignedModerator(UserSnapshot assignedModerator) {
        this.assignedModerator = assignedModerator;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Instant getFlaggedAt() {
        return flaggedAt;
    }

    public void setFlaggedAt(Instant flaggedAt) {
        this.flaggedAt = flaggedAt;
    }

    public String getFlagReason() {
        return flagReason;
    }

    public void setFlagReason(String flagReason) {
        this.flagReason = flagReason;
    }

    public ModerationDecision getDecision() {
        return decision;
    }

    public void setDecision(ModerationDecision decision) {
        this.decision = decision;
    }

    public Boolean getArchived() {
        return archived;
    }

    public void setArchived(Boolean archived) {
        this.archived = archived;
    }

    public Instant getArchivedAt() {
        return archivedAt;
    }

    public void setArchivedAt(Instant archivedAt) {
        this.archivedAt = archivedAt;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    public List<HistoryEntry> getHistory() {
        return history;
    }

    public void setHistory(List<HistoryEntry> history) {
        this.history = history;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public static class UserSnapshot {
        @Field(targetType = FieldType.OBJECT_ID)
        private String userId;
        private String name;

        public UserSnapshot() {
        }

        public UserSnapshot(String userId, String name) {
            this.userId = userId;
            this.name = name;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public static class DecisionActor {
        @Field(targetType = FieldType.OBJECT_ID)
        private String userId;
        private String name;
        private ActorRole role;

        public DecisionActor() {
        }

        public DecisionActor(String userId, String name, ActorRole role) {
            this.userId = userId;
            this.name = name;
            this.role = role;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public ActorRole getRole() {
            return role;
        }

        public void setRole(ActorRole role) {
            this.role = role;
        }
    }

    public static class ModerationDecision {
        private DecisionOutcome outcome;
        private DecisionActor by;
        private String reason;
        private Instant at;

        public ModerationDecision() {
        }

        public ModerationDecision(DecisionOutcome outcome, DecisionActor by, String reason, Instant at) {
            this.outcome = outcome;
            this.by = by;
            this.reason = reason;
            this.at = at;
        }

        public DecisionOutcome getOutcome() {
            return outcome;
        }

        public void setOutcome(DecisionOutcome outcome) {
            this.outcome = outcome;
        }

        public DecisionActor getBy() {
            return by;
        }

        public void setBy(DecisionActor by) {
            this.by = by;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public Instant getAt() {
            return at;
        }

        public void setAt(Instant at) {
            this.at = at;
        }
    }

    public static class HistoryEntry {
        private ModerationAction action;
        private ReviewStatus fromStatus;
        private ReviewStatus toStatus;
        private DecisionActor performedBy;
        private String remarks;
        private Instant at;

        public HistoryEntry() {
        }

        public HistoryEntry(ModerationAction action, ReviewStatus fromStatus, ReviewStatus toStatus,
                            DecisionActor performedBy, String remarks, Instant at) {
            this.action = action;
            this.fromStatus = fromStatus;
            this.toStatus = toStatus;
            this.performedBy = performedBy;
            this.remarks = remarks;
            this.at = at;
        }

        public ModerationAction getAction() {
            return action;
        }

        public void setAction(ModerationAction action) {
            this.action = action;
        }

        public ReviewStatus getFromStatus() {
            return fromStatus;
        }

        public void setFromStatus(ReviewStatus fromStatus) {
            this.fromStatus = fromStatus;
        }

        public ReviewStatus getToStatus() {
            return toStatus;
        }

        public void setToStatus(ReviewStatus toStatus) {
            this.toStatus = toStatus;
        }

        public DecisionActor getPerformedBy() {
            return performedBy;
        }

        public void setPerformedBy(DecisionActor performedBy) {
            this.performedBy = performedBy;
        }

        public String getRemarks() {
            return remarks;
        }

        public void setRemarks(String remarks) {
            this.remarks = remarks;
        }

        public Instant getAt() {
            return at;
        }

        public void setAt(Instant at) {
            this.at = at;
        }
    }
}
