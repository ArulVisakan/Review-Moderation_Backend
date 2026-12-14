package com.reviewmoderation.repository;

import com.reviewmoderation.model.Review;
import com.reviewmoderation.model.enums.ReviewStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewRepository extends MongoRepository<Review, String> {

    Optional<Review> findByReviewNo(String reviewNo);

    List<Review> findByDeletedFalseOrderByCreatedAtDesc();

    List<Review> findByCreatedByUserIdAndDeletedFalseOrderByCreatedAtDesc(String userId);

    long countByStatusAndDeletedFalse(ReviewStatus status);

    long countByDeletedFalse();
}
