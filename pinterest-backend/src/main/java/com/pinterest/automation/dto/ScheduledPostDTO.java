package com.pinterest.automation.dto;

import com.pinterest.automation.entity.ScheduledPost;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduledPostDTO {
    private UUID id;
    private UUID contentId;
    private UUID pinterestAccountId;
    private LocalDateTime scheduledAt;
    private LocalDateTime postedAt;
    private ScheduledPost.PostStatus status;
    private String pinterestPinId;
    private String errorMessage;
    private Integer retryCount;
    private Long engagementCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
