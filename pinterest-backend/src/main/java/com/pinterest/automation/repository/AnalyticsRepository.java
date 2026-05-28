package com.pinterest.automation.repository;

import com.pinterest.automation.entity.Analytics;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AnalyticsRepository extends JpaRepository<Analytics, UUID> {
    Page<Analytics> findByUserIdOrderByMetricDateDesc(UUID userId, Pageable pageable);

    Optional<Analytics> findByUserIdAndMetricDate(UUID userId, LocalDateTime metricDate);

    Page<Analytics> findByUserIdAndMetricDateBetween(UUID userId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    @Query("SELECT a FROM Analytics a WHERE a.user.id = ?1 ORDER BY a.metricDate DESC LIMIT 1")
    Optional<Analytics> findLatestByUserId(UUID userId);
}
