package com.pinterest.automation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsDTO {
    private LocalDateTime metricDate;
    private Long totalPosts;
    private Long successfulPosts;
    private Long failedPosts;
    private Long totalEngagement;
    private Long totalSaves;
    private Long totalClicks;
    private Long totalImpressions;
    private Double averageEngagementRate;
    private String topPerformingNiche;
    private Double apiUsageCost;
}
