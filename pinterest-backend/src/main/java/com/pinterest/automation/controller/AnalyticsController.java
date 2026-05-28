package com.pinterest.automation.controller;

import com.pinterest.automation.dto.ApiResponse;
import com.pinterest.automation.dto.AnalyticsDTO;
import com.pinterest.automation.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/analytics")
@Slf4j
@Tag(name = "Analytics", description = "Analytics and reporting endpoints")
@SecurityRequirement(name = "bearerAuth")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    @Operation(summary = "Get user analytics", description = "Retrieve analytics data for authenticated user")
    public ResponseEntity<ApiResponse<Page<AnalyticsDTO>>> getUserAnalytics(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        UUID userId = (UUID) authentication.getPrincipal();
        Pageable pageable = PageRequest.of(page, size);
        Page<AnalyticsDTO> analytics = analyticsService.getUserAnalytics(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(analytics, "Analytics retrieved successfully", 200));
    }

    @GetMapping("/latest")
    @Operation(summary = "Get latest analytics", description = "Get the most recent analytics data")
    public ResponseEntity<ApiResponse<AnalyticsDTO>> getLatestAnalytics(
            Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        AnalyticsDTO analytics = analyticsService.getLatestAnalytics(userId);
        return ResponseEntity.ok(ApiResponse.success(analytics, "Latest analytics retrieved successfully", 200));
    }

    @GetMapping("/date")
    @Operation(summary = "Get analytics by date", description = "Retrieve analytics for a specific date")
    public ResponseEntity<ApiResponse<AnalyticsDTO>> getAnalyticsByDate(
            Authentication authentication,
            @RequestParam LocalDateTime date) {
        UUID userId = (UUID) authentication.getPrincipal();
        AnalyticsDTO analytics = analyticsService.getAnalyticsByDate(userId, date);
        return ResponseEntity.ok(ApiResponse.success(analytics, "Analytics retrieved successfully", 200));
    }
}
