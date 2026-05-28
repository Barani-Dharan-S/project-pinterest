package com.pinterest.automation.controller;

import com.pinterest.automation.dto.ApiResponse;
import com.pinterest.automation.dto.CreatePromptTemplateRequest;
import com.pinterest.automation.dto.PromptTemplateDTO;
import com.pinterest.automation.dto.UpdatePromptTemplateRequest;
import com.pinterest.automation.entity.PromptTemplate;
import com.pinterest.automation.service.PromptEngineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/prompts")
@Slf4j
@Tag(name = "Prompt Templates", description = "Manage AI prompt templates")
@SecurityRequirement(name = "bearerAuth")
public class PromptTemplateController {

    private final PromptEngineService promptEngineService;

    public PromptTemplateController(PromptEngineService promptEngineService) {
        this.promptEngineService = promptEngineService;
    }

    @GetMapping
    @Operation(summary = "Get prompt templates", description = "Retrieve active prompt templates for current user")
    public ResponseEntity<ApiResponse<List<PromptTemplateDTO>>> getUserPrompts(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        List<PromptTemplate> prompts = promptEngineService.getUserPrompts(userId);
        return ResponseEntity.ok(ApiResponse.success(prompts.stream().map(this::mapToDTO).collect(Collectors.toList()), "Prompts loaded", 200));
    }

    @PostMapping
    @Operation(summary = "Create prompt template", description = "Create a custom prompt template")
    public ResponseEntity<ApiResponse<PromptTemplateDTO>> createPrompt(
            Authentication authentication,
            @Valid @RequestBody CreatePromptTemplateRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        PromptTemplate prompt = promptEngineService.saveCustomPrompt(userId, request.getPromptType(), request.getName(), request.getTemplate(), request.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(mapToDTO(prompt), "Prompt template created", 201));
    }

    @PutMapping("/{promptId}")
    @Operation(summary = "Update prompt template", description = "Update an existing prompt template")
    public ResponseEntity<ApiResponse<PromptTemplateDTO>> updatePrompt(
            @PathVariable UUID promptId,
            @Valid @RequestBody UpdatePromptTemplateRequest request) {
        PromptTemplate prompt = promptEngineService.updatePromptTemplate(
                promptId,
                request.getName(),
                request.getPromptType(),
                request.getTemplate(),
                request.getDescription());
        return ResponseEntity.ok(ApiResponse.success(mapToDTO(prompt), "Prompt template updated", 200));
    }

    @DeleteMapping("/{promptId}")
    @Operation(summary = "Deactivate prompt template", description = "Soft delete or deactivate prompt template")
    public ResponseEntity<ApiResponse<Void>> deactivatePrompt(
            @PathVariable UUID promptId) {
        promptEngineService.deactivatePrompt(promptId);
        return ResponseEntity.ok(ApiResponse.success(null, "Prompt template deactivated", 200));
    }

    private PromptTemplateDTO mapToDTO(PromptTemplate prompt) {
        return PromptTemplateDTO.builder()
                .id(prompt.getId())
                .name(prompt.getName())
                .promptType(prompt.getPromptType())
                .template(prompt.getTemplate())
                .description(prompt.getDescription())
                .version(prompt.getVersion())
                .isActive(prompt.getIsActive())
                .isGlobal(prompt.getIsGlobal())
                .createdAt(prompt.getCreatedAt())
                .updatedAt(prompt.getUpdatedAt())
                .build();
    }
}
