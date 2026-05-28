package com.pinterest.automation.repository;

import com.pinterest.automation.entity.ScheduledPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ScheduledPostRepository extends JpaRepository<ScheduledPost, UUID> {
    Page<ScheduledPost> findByUserId(UUID userId, Pageable pageable);

    Page<ScheduledPost> findByUserIdAndStatus(UUID userId, ScheduledPost.PostStatus status, Pageable pageable);

    @Query("SELECT sp FROM ScheduledPost sp WHERE sp.status = 'PENDING' AND sp.scheduledAt <= ?1 ORDER BY sp.scheduledAt ASC")
    List<ScheduledPost> findPendingPostsToPublish(LocalDateTime currentTime);

    @Query("SELECT sp FROM ScheduledPost sp WHERE sp.status = 'RETRY' AND sp.lastRetryAt <= ?1 AND sp.retryCount < sp.maxRetries ORDER BY sp.lastRetryAt ASC")
    List<ScheduledPost> findPostsForRetry(LocalDateTime currentTime);

    Page<ScheduledPost> findByUserIdAndPostedAtBetween(UUID userId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    Long countByUserIdAndStatus(UUID userId, ScheduledPost.PostStatus status);

    @Query("SELECT COALESCE(SUM(sp.engagementCount), 0) FROM ScheduledPost sp WHERE sp.user.id = ?1 AND sp.status = 'POSTED'")
    Long getTotalEngagement(UUID userId);
}
