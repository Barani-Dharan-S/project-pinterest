package com.pinterest.automation.service;

import com.pinterest.automation.dto.ScheduledPostDTO;
import com.pinterest.automation.dto.SchedulePostRequest;
import com.pinterest.automation.entity.GeneratedContent;
import com.pinterest.automation.entity.ScheduledPost;
import com.pinterest.automation.entity.ScheduledPost.PostStatus;
import com.pinterest.automation.exception.ResourceNotFoundException;
import com.pinterest.automation.repository.GeneratedContentRepository;
import com.pinterest.automation.repository.PinterestAccountRepository;
import com.pinterest.automation.repository.ScheduledPostRepository;
import com.pinterest.automation.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@Slf4j
public class SchedulingService {

    private final ScheduledPostRepository scheduledPostRepository;
    private final GeneratedContentRepository contentRepository;
    private final UserRepository userRepository;
    private final PinterestAccountRepository pinterestAccountRepository;

    public SchedulingService(ScheduledPostRepository scheduledPostRepository,
                            GeneratedContentRepository contentRepository,
                            UserRepository userRepository,
                            PinterestAccountRepository pinterestAccountRepository) {
        this.scheduledPostRepository = scheduledPostRepository;
        this.contentRepository = contentRepository;
        this.userRepository = userRepository;
        this.pinterestAccountRepository = pinterestAccountRepository;
    }

    @Transactional
    public ScheduledPostDTO schedulePost(UUID userId, SchedulePostRequest request) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        var content = contentRepository.findById(request.getContentId())
                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));

        var pinterestAccount = pinterestAccountRepository.findByUserIdAndId(userId, request.getPinterestAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Pinterest account not found"));

        ScheduledPost post = ScheduledPost.builder()
                .user(user)
                .content(content)
                .pinterestAccount(pinterestAccount)
                .scheduledAt(request.getScheduledAt())
                .status(PostStatus.PENDING)
                .retryCount(0)
                .maxRetries(3)
                .build();

        post = scheduledPostRepository.save(post);
        log.info("Post scheduled - ID: {}, Scheduled for: {}", post.getId(), request.getScheduledAt());

        return mapToDTO(post);
    }

    public Page<ScheduledPostDTO> getUserScheduledPosts(UUID userId, Pageable pageable) {
        return scheduledPostRepository.findByUserId(userId, pageable).map(this::mapToDTO);
    }

    public Page<ScheduledPostDTO> getPostsByStatus(UUID userId, PostStatus status, Pageable pageable) {
        return scheduledPostRepository.findByUserIdAndStatus(userId, status, pageable).map(this::mapToDTO);
    }

    @Transactional
    public void cancelScheduledPost(UUID userId, UUID postId) {
        var post = scheduledPostRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Scheduled post not found"));

        if (!post.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized to cancel this post");
        }

        post.setStatus(PostStatus.CANCELLED);
        scheduledPostRepository.save(post);
        log.info("Post cancelled - ID: {}", postId);
    }

    @Transactional
    public void reschedulePost(UUID userId, UUID postId, LocalDateTime newScheduledAt) {
        var post = scheduledPostRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Scheduled post not found"));

        if (!post.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized to reschedule this post");
        }

        post.setScheduledAt(newScheduledAt);
        scheduledPostRepository.save(post);
        log.info("Post rescheduled - ID: {}, New time: {}", postId, newScheduledAt);
    }

    public Long getPostCountByStatus(UUID userId, PostStatus status) {
        return scheduledPostRepository.countByUserIdAndStatus(userId, status);
    }

    public Long getTotalEngagement(UUID userId) {
        return scheduledPostRepository.getTotalEngagement(userId);
    }

    private ScheduledPostDTO mapToDTO(ScheduledPost post) {
        return ScheduledPostDTO.builder()
                .id(post.getId())
                .contentId(post.getContent().getId())
                .pinterestAccountId(post.getPinterestAccount() != null ? post.getPinterestAccount().getId() : null)
                .scheduledAt(post.getScheduledAt())
                .postedAt(post.getPostedAt())
                .status(post.getStatus())
                .pinterestPinId(post.getPinterestPinId())
                .errorMessage(post.getErrorMessage())
                .retryCount(post.getRetryCount())
                .engagementCount(post.getEngagementCount())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
}
