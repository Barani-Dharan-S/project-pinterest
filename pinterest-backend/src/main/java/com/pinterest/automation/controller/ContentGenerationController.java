package com.pinterest.automation.controller;

import com.pinterest.automation.dto.ApiResponse;
import com.pinterest.automation.dto.AIContentGenerationRequest;
import com.pinterest.automation.dto.GeneratedContentDTO;
import com.pinterest.automation.service.ContentGenerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/content")
@Slf4j
@Tag(name = "Content Generation", description = "AI-powered content generation endpoints")
@SecurityRequirement(name = "bearerAuth")
public class ContentGenerationController {

    private final ContentGenerationService contentGenerationService;

    public ContentGenerationController(ContentGenerationService contentGenerationService) {
        this.contentGenerationService = contentGenerationService;
    }

    @PostMapping("/generate")
    @Operation(summary = "Generate AI content", description = "Generate Pinterest content using AI")
    public ResponseEntity<ApiResponse<GeneratedContentDTO>> generateContent(
            Authentication authentication,
            @Valid @RequestBody AIContentGenerationRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        log.info("Generate content request from user: {}", userId);
        GeneratedContentDTO content = contentGenerationService.generateContent(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(content, "Content generated successfully", 201));
    }

    @GetMapping
    @Operation(summary = "Get user content", description = "Retrieve all generated content for authenticated user")
    public ResponseEntity<ApiResponse<Page<GeneratedContentDTO>>> getUserContent(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID userId = (UUID) authentication.getPrincipal();
        Pageable pageable = PageRequest.of(page, size);
        Page<GeneratedContentDTO> content = contentGenerationService.getUserContent(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(content, "Content retrieved successfully", 200));
    }

    @GetMapping("/niche/{niche}")
    @Operation(summary = "Get content by niche", description = "Retrieve generated content filtered by niche")
    public ResponseEntity<ApiResponse<Page<GeneratedContentDTO>>> getContentByNiche(
            Authentication authentication,
            @PathVariable String niche,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID userId = (UUID) authentication.getPrincipal();
        Pageable pageable = PageRequest.of(page, size);
        Page<GeneratedContentDTO> content = contentGenerationService.getContentByNiche(userId, niche, pageable);
        return ResponseEntity.ok(ApiResponse.success(content, "Content retrieved successfully", 200));
    }

    @PostMapping("/{contentId}/approve")
    @Operation(summary = "Approve content", description = "Mark content as approved")
    public ResponseEntity<ApiResponse<GeneratedContentDTO>> approveContent(
            Authentication authentication,
            @PathVariable UUID contentId) {
        UUID userId = (UUID) authentication.getPrincipal();
        GeneratedContentDTO content = contentGenerationService.approveContent(userId, contentId);
        return ResponseEntity.ok(ApiResponse.success(content, "Content approved successfully", 200));
    }

    @PostMapping("/{contentId}/reject")
    @Operation(summary = "Reject content", description = "Mark content as rejected")
    public ResponseEntity<ApiResponse<GeneratedContentDTO>> rejectContent(
            Authentication authentication,
            @PathVariable UUID contentId) {
        UUID userId = (UUID) authentication.getPrincipal();
        GeneratedContentDTO content = contentGenerationService.rejectContent(userId, contentId);
        return ResponseEntity.ok(ApiResponse.success(content, "Content rejected successfully", 200));
    }
}
