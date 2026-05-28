package com.pinterest.automation.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "analytics", indexes = {
    @Index(name = "idx_analytics_user", columnList = "user_id"),
    @Index(name = "idx_analytics_date", columnList = "metric_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Analytics {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "metric_date", nullable = false)
    private LocalDateTime metricDate;

    @Column(name = "total_posts", nullable = false)
    @Builder.Default
    private Long totalPosts = 0L;

    @Column(name = "successful_posts", nullable = false)
    @Builder.Default
    private Long successfulPosts = 0L;

    @Column(name = "failed_posts", nullable = false)
    @Builder.Default
    private Long failedPosts = 0L;

    @Column(name = "total_engagement", nullable = false)
    @Builder.Default
    private Long totalEngagement = 0L;

    @Column(name = "total_saves", nullable = false)
    @Builder.Default
    private Long totalSaves = 0L;

    @Column(name = "total_clicks", nullable = false)
    @Builder.Default
    private Long totalClicks = 0L;

    @Column(name = "total_impressions", nullable = false)
    @Builder.Default
    private Long totalImpressions = 0L;

    @Column(name = "average_engagement_rate")
    private Double averageEngagementRate;

    @Column(name = "top_performing_niche")
    private String topPerformingNiche;

    @Column(name = "api_usage_cost")
    private Double apiUsageCost;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
