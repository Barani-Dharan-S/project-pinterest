package com.pinterest.automation.dto;

import com.pinterest.automation.entity.PromptTemplate.PromptType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreatePromptTemplateRequest {
    @NotBlank
    @Size(max = 120)
    private String name;

    @NotNull
    private PromptType promptType;

    @NotBlank
    private String template;

    @Size(max = 300)
    private String description;
}
