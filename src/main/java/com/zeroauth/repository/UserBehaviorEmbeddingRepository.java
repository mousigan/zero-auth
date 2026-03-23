package com.zeroauth.repository;

import com.zeroauth.model.UserBehaviorEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface UserBehaviorEmbeddingRepository extends JpaRepository<UserBehaviorEmbedding, UUID> {
    List<UserBehaviorEmbedding> findByUserIdAndCreatedAtAfter(String userId, LocalDateTime since);
    long countByUserId(String userId);

    @Query("SELECT DISTINCT e.userId FROM UserBehaviorEmbedding e")
    List<String> findDistinctUserIds();
}
