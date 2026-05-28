package com.pinterest.automation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PinterestAccountRequest {
    @NotBlank
    private String pinterestUserId;

    @NotBlank
    private String username;

    @NotBlank
    private String accessToken;

    @NotBlank
    private String refreshToken;

    @NotBlank
    private String boardId;

    @NotBlank
    private String boardName;
}
