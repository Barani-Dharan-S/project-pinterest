package com.pinterest.automation.repository;

import com.pinterest.automation.entity.PromptTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PromptTemplateRepository extends JpaRepository<PromptTemplate, UUID> {
    Page<PromptTemplate> findByUserIdAndIsActive(UUID userId, Boolean isActive, Pageable pageable);

    Optional<PromptTemplate> findByUserIdAndName(UUID userId, String name);

    List<PromptTemplate> findByPromptTypeAndIsGlobalTrue(PromptTemplate.PromptType promptType);

    List<PromptTemplate> findByUserIdAndPromptTypeAndIsActive(UUID userId, PromptTemplate.PromptType promptType, Boolean isActive);

    List<PromptTemplate> findByPromptTypeAndIsGlobalAndIsActive(PromptTemplate.PromptType promptType, Boolean isGlobal, Boolean isActive);
}
