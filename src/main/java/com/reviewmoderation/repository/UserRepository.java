package com.reviewmoderation.repository;

import com.reviewmoderation.model.User;
import com.reviewmoderation.model.UserRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByRole(UserRole role);

    long countByActiveTrue();

    List<User> findTop5ByOrderByCreatedAtDesc();
}
