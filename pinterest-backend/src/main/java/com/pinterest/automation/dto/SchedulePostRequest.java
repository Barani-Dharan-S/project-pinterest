package com.pinterest.automation.dto;

import jakarta.validation.constraints.NotNull;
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
public class SchedulePostRequest {
    @NotNull(message = "Content ID is required")
    private UUID contentId;

    @NotNull(message = "Scheduled date is required")
    private LocalDateTime scheduledAt;

    private UUID pinterestAccountId;
}
