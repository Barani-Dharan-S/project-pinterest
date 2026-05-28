package com.pinterest.automation.dto;

import com.pinterest.automation.entity.GeneratedContent;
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
public class GeneratedContentDTO {
    private UUID id;
    private String niche;
    private String topic;
    private String style;
    private String targetAudience;
    private String title;
    private String description;
    private String hashtags;
    private String imagePrompt;
    private String keywords;
    private String cta;
    private Double viralityScore;
    private Double seoScore;
    private Boolean isDuplicate;
    private String imageUrl;
    private GeneratedContent.ContentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
