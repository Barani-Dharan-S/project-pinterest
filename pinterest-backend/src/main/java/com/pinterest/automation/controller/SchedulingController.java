package com.pinterest.automation.controller;

import com.pinterest.automation.dto.ApiResponse;
import com.pinterest.automation.dto.ScheduledPostDTO;
import com.pinterest.automation.dto.SchedulePostRequest;
import com.pinterest.automation.entity.ScheduledPost.PostStatus;
import com.pinterest.automation.service.SchedulingService;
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

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/scheduler")
@Slf4j
@Tag(name = "Scheduling", description = "Pinterest post scheduling endpoints")
@SecurityRequirement(name = "bearerAuth")
public class SchedulingController {

    private final SchedulingService schedulingService;

    public SchedulingController(SchedulingService schedulingService) {
        this.schedulingService = schedulingService;
    }

    @PostMapping
    @Operation(summary = "Schedule post", description = "Schedule a post for publishing")
    public ResponseEntity<ApiResponse<ScheduledPostDTO>> schedulePost(
            Authentication authentication,
            @Valid @RequestBody SchedulePostRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        log.info("Schedule post request from user: {}", userId);
        ScheduledPostDTO post = schedulingService.schedulePost(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(post, "Post scheduled successfully", 201));
    }

    @GetMapping
    @Operation(summary = "Get scheduled posts", description = "Retrieve all scheduled posts")
    public ResponseEntity<ApiResponse<Page<ScheduledPostDTO>>> getScheduledPosts(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID userId = (UUID) authentication.getPrincipal();
        Pageable pageable = PageRequest.of(page, size);
        Page<ScheduledPostDTO> posts = schedulingService.getUserScheduledPosts(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(posts, "Posts retrieved successfully", 200));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get posts by status", description = "Retrieve posts filtered by status")
    public ResponseEntity<ApiResponse<Page<ScheduledPostDTO>>> getPostsByStatus(
            Authentication authentication,
            @PathVariable PostStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID userId = (UUID) authentication.getPrincipal();
        Pageable pageable = PageRequest.of(page, size);
        Page<ScheduledPostDTO> posts = schedulingService.getPostsByStatus(userId, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(posts, "Posts retrieved successfully", 200));
    }

    @DeleteMapping("/{postId}")
    @Operation(summary = "Cancel scheduled post", description = "Cancel a scheduled post")
    public ResponseEntity<ApiResponse<Void>> cancelPost(
            Authentication authentication,
            @PathVariable UUID postId) {
        UUID userId = (UUID) authentication.getPrincipal();
        schedulingService.cancelScheduledPost(userId, postId);
        return ResponseEntity.ok(ApiResponse.success(null, "Post cancelled successfully", 200));
    }

    @PutMapping("/{postId}/reschedule")
    @Operation(summary = "Reschedule post", description = "Change scheduled time for a post")
    public ResponseEntity<ApiResponse<Void>> reschedulePost(
            Authentication authentication,
            @PathVariable UUID postId,
            @RequestParam LocalDateTime newScheduledAt) {
        UUID userId = (UUID) authentication.getPrincipal();
        schedulingService.reschedulePost(userId, postId, newScheduledAt);
        return ResponseEntity.ok(ApiResponse.success(null, "Post rescheduled successfully", 200));
    }

    @GetMapping("/stats/total")
    @Operation(summary = "Get post count by status", description = "Get count of posts by status")
    public ResponseEntity<ApiResponse<Long>> getPostCountByStatus(
            Authentication authentication,
            @RequestParam PostStatus status) {
        UUID userId = (UUID) authentication.getPrincipal();
        Long count = schedulingService.getPostCountByStatus(userId, status);
        return ResponseEntity.ok(ApiResponse.success(count, "Count retrieved successfully", 200));
    }
}
