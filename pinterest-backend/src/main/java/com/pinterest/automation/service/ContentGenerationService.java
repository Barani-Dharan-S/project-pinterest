package com.pinterest.automation.service;

import com.pinterest.automation.ai.AIIntegrationService;
import com.pinterest.automation.dto.AIContentGenerationRequest;
import com.pinterest.automation.dto.GeneratedContentDTO;
import com.pinterest.automation.entity.GeneratedContent;
import com.pinterest.automation.entity.GeneratedContent.ContentStatus;
import com.pinterest.automation.exception.ResourceNotFoundException;
import com.pinterest.automation.repository.GeneratedContentRepository;
import com.pinterest.automation.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@Slf4j
public class ContentGenerationService {

    private final GeneratedContentRepository contentRepository;
    private final UserRepository userRepository;
    private final AIIntegrationService aiIntegrationService;

    public ContentGenerationService(GeneratedContentRepository contentRepository,
                                   UserRepository userRepository,
                                   AIIntegrationService aiIntegrationService) {
        this.contentRepository = contentRepository;
        this.userRepository = userRepository;
        this.aiIntegrationService = aiIntegrationService;
    }

    @Transactional
    public GeneratedContentDTO generateContent(UUID userId, AIContentGenerationRequest request) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        log.info("Generating content for user: {} with niche: {}", userId, request.getNiche());

        // Generate title
        String title = aiIntegrationService.generateTitle(userId, request);
        
        // Generate description
        String description = aiIntegrationService.generateDescription(userId, request, title);
        
        // Generate hashtags
        String hashtags = request.toString().contains("true") ? aiIntegrationService.generateHashtags(userId, request) : "";
        
        // Generate image prompt
        String imagePrompt = request.getGenerateImagePrompt() ? 
                aiIntegrationService.generateImagePrompt(userId, request) : "";
        
        // Generate SEO keywords
        String keywords = request.getGenerateSEOKeywords() ?
                aiIntegrationService.generateSEOKeywords(userId, request) : "";
        
        // Score virality
        Double viralityScore = request.getScoreVirality() ?
                aiIntegrationService.scoreVirality(userId, title, description, hashtags) : 0.0;

        // Check for duplicates
        GeneratedContent duplicate = contentRepository.findDuplicate(userId, title, description).orElse(null);
        boolean isDuplicate = duplicate != null;

        GeneratedContent content = GeneratedContent.builder()
                .user(user)
                .niche(request.getNiche())
                .topic(request.getTopic())
                .style(request.getStyle())
                .targetAudience(request.getTargetAudience())
                .title(title)
                .description(description)
                .hashtags(hashtags)
                .imagePrompt(imagePrompt)
                .keywords(keywords)
                .viralityScore(viralityScore)
                .isDuplicate(isDuplicate)
                .status(ContentStatus.DRAFT)
                .build();

        content = contentRepository.save(content);
        log.info("Content generated successfully - ID: {}, Virality Score: {}", content.getId(), viralityScore);

        return mapToDTO(content);
    }

    public Page<GeneratedContentDTO> getUserContent(UUID userId, Pageable pageable) {
        return contentRepository.findByUserId(userId, pageable).map(this::mapToDTO);
    }

    public Page<GeneratedContentDTO> getContentByNiche(UUID userId, String niche, Pageable pageable) {
        return contentRepository.findByUserIdAndNiche(userId, niche, pageable).map(this::mapToDTO);
    }

    public GeneratedContentDTO approveContent(UUID userId, UUID contentId) {
        GeneratedContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));

        if (!content.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized to approve this content");
        }

        content.setStatus(ContentStatus.APPROVED);
        content = contentRepository.save(content);
        log.info("Content approved - ID: {}", contentId);
        
        return mapToDTO(content);
    }

    public GeneratedContentDTO rejectContent(UUID userId, UUID contentId) {
        GeneratedContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));

        if (!content.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized to reject this content");
        }

        content.setStatus(ContentStatus.REJECTED);
        content = contentRepository.save(content);
        log.info("Content rejected - ID: {}", contentId);
        
        return mapToDTO(content);
    }

    private GeneratedContentDTO mapToDTO(GeneratedContent content) {
        return GeneratedContentDTO.builder()
                .id(content.getId())
                .niche(content.getNiche())
                .topic(content.getTopic())
                .style(content.getStyle())
                .targetAudience(content.getTargetAudience())
                .title(content.getTitle())
                .description(content.getDescription())
                .hashtags(content.getHashtags())
                .imagePrompt(content.getImagePrompt())
                .keywords(content.getKeywords())
                .viralityScore(content.getViralityScore())
                .seoScore(content.getSeoScore())
                .isDuplicate(content.getIsDuplicate())
                .imageUrl(content.getImageUrl())
                .status(content.getStatus())
                .createdAt(content.getCreatedAt())
                .updatedAt(content.getUpdatedAt())
                .build();
    }
}
