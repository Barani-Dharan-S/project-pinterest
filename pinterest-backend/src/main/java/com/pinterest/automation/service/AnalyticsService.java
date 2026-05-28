package com.pinterest.automation.service;

import com.pinterest.automation.dto.AnalyticsDTO;
import com.pinterest.automation.entity.Analytics;
import com.pinterest.automation.entity.ScheduledPost;
import com.pinterest.automation.exception.ResourceNotFoundException;
import com.pinterest.automation.repository.AIUsageLogRepository;
import com.pinterest.automation.repository.AnalyticsRepository;
import com.pinterest.automation.repository.ScheduledPostRepository;
import com.pinterest.automation.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@Slf4j
public class AnalyticsService {

    private final AnalyticsRepository analyticsRepository;
    private final ScheduledPostRepository scheduledPostRepository;
    private final AIUsageLogRepository aiUsageLogRepository;
    private final UserRepository userRepository;

    public AnalyticsService(AnalyticsRepository analyticsRepository,
                           ScheduledPostRepository scheduledPostRepository,
                           AIUsageLogRepository aiUsageLogRepository,
                           UserRepository userRepository) {
        this.analyticsRepository = analyticsRepository;
        this.scheduledPostRepository = scheduledPostRepository;
        this.aiUsageLogRepository = aiUsageLogRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    @Scheduled(cron = "0 0 * * * *")  // Every hour
    public void updateDailyAnalytics() {
        var users = userRepository.findAll();
        LocalDateTime now = LocalDateTime.now();

        users.forEach(user -> {
            LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
            LocalDateTime endOfDay = now.toLocalDate().atTime(23, 59, 59);

            Long totalPosts = scheduledPostRepository.countByUserIdAndStatus(user.getId(), ScheduledPost.PostStatus.POSTED);
            Long successfulPosts = totalPosts;
            Long failedPosts = scheduledPostRepository.countByUserIdAndStatus(user.getId(), ScheduledPost.PostStatus.FAILED);
            Long totalEngagement = scheduledPostRepository.getTotalEngagement(user.getId());
            Double apiCost = aiUsageLogRepository.getCostSinceDate(user.getId(), startOfDay);

            Optional<Analytics> existingAnalytics = analyticsRepository
                    .findByUserIdAndMetricDate(user.getId(), now);

            Analytics analytics;
            if (existingAnalytics.isPresent()) {
                analytics = existingAnalytics.get();
                analytics.setTotalPosts(totalPosts);
                analytics.setSuccessfulPosts(successfulPosts);
                analytics.setFailedPosts(failedPosts);
                analytics.setTotalEngagement(totalEngagement);
                analytics.setApiUsageCost(apiCost);
            } else {
                analytics = Analytics.builder()
                        .user(user)
                        .metricDate(now)
                        .totalPosts(totalPosts)
                        .successfulPosts(successfulPosts)
                        .failedPosts(failedPosts)
                        .totalEngagement(totalEngagement)
                        .apiUsageCost(apiCost)
                        .build();
            }

            analyticsRepository.save(analytics);
        });

        log.info("Daily analytics updated for all users");
    }

    public Page<AnalyticsDTO> getUserAnalytics(UUID userId, Pageable pageable) {
        userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return analyticsRepository.findByUserIdOrderByMetricDateDesc(userId, pageable)
                .map(this::mapToDTO);
    }

    public AnalyticsDTO getLatestAnalytics(UUID userId) {
        userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Analytics analytics = analyticsRepository.findLatestByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No analytics data found"));
        return mapToDTO(analytics);
    }

    public AnalyticsDTO getAnalyticsByDate(UUID userId, LocalDateTime date) {
        Analytics analytics = analyticsRepository.findByUserIdAndMetricDate(userId, date)
                .orElseThrow(() -> new ResourceNotFoundException("Analytics data not found for the given date"));
        return mapToDTO(analytics);
    }

    private AnalyticsDTO mapToDTO(Analytics analytics) {
        return AnalyticsDTO.builder()
                .metricDate(analytics.getMetricDate())
                .totalPosts(analytics.getTotalPosts())
                .successfulPosts(analytics.getSuccessfulPosts())
                .failedPosts(analytics.getFailedPosts())
                .totalEngagement(analytics.getTotalEngagement())
                .totalSaves(analytics.getTotalSaves())
                .totalClicks(analytics.getTotalClicks())
                .totalImpressions(analytics.getTotalImpressions())
                .averageEngagementRate(analytics.getAverageEngagementRate())
                .topPerformingNiche(analytics.getTopPerformingNiche())
                .apiUsageCost(analytics.getApiUsageCost())
                .build();
    }
}
