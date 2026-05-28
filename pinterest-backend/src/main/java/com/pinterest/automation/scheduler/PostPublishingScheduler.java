package com.pinterest.automation.scheduler;

import com.pinterest.automation.entity.ScheduledPost;
import com.pinterest.automation.repository.ScheduledPostRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class PostPublishingScheduler {

    private final ScheduledPostRepository scheduledPostRepository;
    private final PinterestPostingService pinterestPostingService;

    public PostPublishingScheduler(ScheduledPostRepository scheduledPostRepository,
                                  PinterestPostingService pinterestPostingService) {
        this.scheduledPostRepository = scheduledPostRepository;
        this.pinterestPostingService = pinterestPostingService;
    }

    @Scheduled(fixedRate = 60000)  // Check every minute
    @Transactional
    public void publishScheduledPosts() {
        log.debug("Checking for scheduled posts to publish...");
        
        List<ScheduledPost> pendingPosts = scheduledPostRepository
                .findPendingPostsToPublish(LocalDateTime.now());

        for (ScheduledPost post : pendingPosts) {
            try {
                pinterestPostingService.publishPost(post);
                post.setStatus(ScheduledPost.PostStatus.POSTED);
                post.setPostedAt(LocalDateTime.now());
                scheduledPostRepository.save(post);
                log.info("Post published successfully - ID: {}", post.getId());
            } catch (Exception e) {
                log.error("Failed to publish post - ID: {}, Error: {}", post.getId(), e.getMessage());
                post.setErrorMessage(e.getMessage());
                post.setStatus(ScheduledPost.PostStatus.FAILED);
                scheduledPostRepository.save(post);
            }
        }
    }

    @Scheduled(fixedRate = 300000)  // Check every 5 minutes
    @Transactional
    public void retryFailedPosts() {
        log.debug("Checking for failed posts to retry...");
        
        List<ScheduledPost> failedPosts = scheduledPostRepository
                .findPostsForRetry(LocalDateTime.now().minusMinutes(5));

        for (ScheduledPost post : failedPosts) {
            if (post.getRetryCount() < post.getMaxRetries()) {
                try {
                    pinterestPostingService.publishPost(post);
                    post.setStatus(ScheduledPost.PostStatus.POSTED);
                    post.setPostedAt(LocalDateTime.now());
                    scheduledPostRepository.save(post);
                    log.info("Post published successfully on retry - ID: {}, Attempt: {}", 
                            post.getId(), post.getRetryCount());
                } catch (Exception e) {
                    log.warn("Retry failed for post - ID: {}, Attempt: {}", 
                            post.getId(), post.getRetryCount());
                    post.setRetryCount(post.getRetryCount() + 1);
                    post.setLastRetryAt(LocalDateTime.now());
                    post.setErrorMessage(e.getMessage());
                    post.setStatus(ScheduledPost.PostStatus.RETRY);
                    scheduledPostRepository.save(post);
                }
            } else {
                post.setStatus(ScheduledPost.PostStatus.FAILED);
                scheduledPostRepository.save(post);
                log.error("Post exhausted retry attempts - ID: {}", post.getId());
            }
        }
    }
}
