package com.pinterest.automation.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "prompt_templates", indexes = {
    @Index(name = "idx_prompt_user", columnList = "user_id"),
    @Index(name = "idx_prompt_type", columnList = "prompt_type")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromptTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "prompt_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private PromptType promptType;

    @Column(name = "template", columnDefinition = "TEXT", nullable = false)
    private String template;

    @Column(name = "version", nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_global", nullable = false)
    @Builder.Default
    private Boolean isGlobal = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public enum PromptType {
        TITLE_GENERATION,
        DESCRIPTION_GENERATION,
        HASHTAG_GENERATION,
        IMAGE_PROMPT_GENERATION,
        SEO_KEYWORD_GENERATION,
        VIRALITY_SCORING
    }
}
