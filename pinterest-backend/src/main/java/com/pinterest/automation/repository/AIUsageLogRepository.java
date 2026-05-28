package com.pinterest.automation.repository;

import com.pinterest.automation.entity.AIUsageLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;

@Repository
public interface AIUsageLogRepository extends JpaRepository<AIUsageLog, UUID> {
    Page<AIUsageLog> findByUserId(UUID userId, Pageable pageable);

    Page<AIUsageLog> findByUserIdAndCreatedAtBetween(UUID userId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    @Query("SELECT COALESCE(SUM(aul.cost), 0) FROM AIUsageLog aul WHERE aul.user.id = ?1")
    Double getTotalCostByUser(UUID userId);

    @Query("SELECT COALESCE(SUM(aul.cost), 0) FROM AIUsageLog aul WHERE aul.user.id = ?1 AND aul.createdAt >= ?2")
    Double getCostSinceDate(UUID userId, LocalDateTime date);

    @Query("SELECT COALESCE(SUM(aul.totalTokens), 0) FROM AIUsageLog aul WHERE aul.user.id = ?1 AND aul.createdAt >= ?2")
    Long getTotalTokensSinceDate(UUID userId, LocalDateTime date);
}
