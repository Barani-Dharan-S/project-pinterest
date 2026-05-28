package com.pinterest.automation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIContentGenerationRequest {
    @NotBlank(message = "Niche is required")
    private String niche;

    @NotBlank(message = "Topic is required")
    private String topic;

    private String style;

    private String targetAudience;

    @Builder.Default
    private Boolean generateImagePrompt = true;

    @Builder.Default
    private Boolean generateSEOKeywords = true;

    @Builder.Default
    private Boolean scoreVirality = true;
}
