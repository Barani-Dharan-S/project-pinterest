package com.pinterest.automation.repository;

import com.pinterest.automation.entity.GeneratedContent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GeneratedContentRepository extends JpaRepository<GeneratedContent, UUID> {
    Page<GeneratedContent> findByUserId(UUID userId, Pageable pageable);

    Page<GeneratedContent> findByUserIdAndNiche(UUID userId, String niche, Pageable pageable);

    Page<GeneratedContent> findByUserIdAndStatus(UUID userId, GeneratedContent.ContentStatus status, Pageable pageable);

    List<GeneratedContent> findByUserIdAndIsDuplicateTrue(UUID userId);

    @Query("SELECT gc FROM GeneratedContent gc WHERE gc.user.id = ?1 AND gc.title = ?2 AND gc.description = ?3")
    Optional<GeneratedContent> findDuplicate(UUID userId, String title, String description);

    @Query("SELECT gc FROM GeneratedContent gc WHERE gc.user.id = ?1 ORDER BY gc.viralityScore DESC LIMIT 10")
    List<GeneratedContent> findTop10ByVirality(UUID userId);

    @Query("SELECT gc FROM GeneratedContent gc WHERE gc.user.id = ?1 AND gc.createdAt >= ?2 ORDER BY gc.viralityScore DESC")
    List<GeneratedContent> findRecentByVirality(UUID userId, LocalDateTime since);
}
