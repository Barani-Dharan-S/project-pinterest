package com.pinterest.automation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PinterestAccountDTO {
    private UUID id;
    private String pinterestUserId;
    private String username;
    private String boardId;
    private String boardName;
    private Boolean isActive;
    private LocalDateTime tokenExpiresAt;
    private LocalDateTime lastSyncedAt;
    private LocalDateTime createdAt;
}
