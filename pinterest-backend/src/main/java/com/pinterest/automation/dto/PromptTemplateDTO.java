package com.pinterest.automation.dto;

import com.pinterest.automation.entity.PromptTemplate.PromptType;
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
public class PromptTemplateDTO {
    private UUID id;
    private String name;
    private PromptType promptType;
    private String template;
    private String description;
    private Integer version;
    private Boolean isActive;
    private Boolean isGlobal;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
