package com.pinterest.automation.controller;

import com.pinterest.automation.dto.ApiResponse;
import com.pinterest.automation.dto.PinterestAccountDTO;
import com.pinterest.automation.dto.PinterestAccountRequest;
import com.pinterest.automation.dto.UpdateUserProfileRequest;
import com.pinterest.automation.dto.UserProfileDTO;
import com.pinterest.automation.entity.PinterestAccount;
import com.pinterest.automation.entity.User;
import com.pinterest.automation.service.PinterestAccountService;
import com.pinterest.automation.service.UserService;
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

import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/settings")
@Slf4j
@Tag(name = "Settings", description = "User profile and Pinterest account settings")
@SecurityRequirement(name = "bearerAuth")
public class SettingsController {

    private final UserService userService;
    private final PinterestAccountService pinterestAccountService;

    public SettingsController(UserService userService, PinterestAccountService pinterestAccountService) {
        this.userService = userService;
        this.pinterestAccountService = pinterestAccountService;
    }

    @GetMapping("/profile")
    @Operation(summary = "Get current profile", description = "Retrieve current user profile details")
    public ResponseEntity<ApiResponse<UserProfileDTO>> getProfile(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        User user = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success(mapUserToProfileDTO(user), "Profile loaded", 200));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update profile", description = "Update user profile fields")
    public ResponseEntity<ApiResponse<UserProfileDTO>> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateUserProfileRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        userService.updateUserProfile(userId, request.getFirstName(), request.getLastName(), request.getBio(), request.getPhoneNumber());
        User user = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success(mapUserToProfileDTO(user), "Profile updated", 200));
    }

    @GetMapping("/pinterest-accounts")
    @Operation(summary = "List Pinterest accounts", description = "Retrieve connected Pinterest accounts")
    public ResponseEntity<ApiResponse<Page<PinterestAccountDTO>>> getAccounts(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID userId = (UUID) authentication.getPrincipal();
        Pageable pageable = PageRequest.of(page, size);
        Page<PinterestAccount> accountPage = pinterestAccountService.getUserAccounts(userId, pageable);
        Page<PinterestAccountDTO> dtoPage = accountPage.map(this::mapAccountToDTO);
        return ResponseEntity.ok(ApiResponse.success(dtoPage, "Accounts loaded", 200));
    }

    @PostMapping("/pinterest-accounts")
    @Operation(summary = "Add Pinterest account", description = "Add a new Pinterest account")
    public ResponseEntity<ApiResponse<PinterestAccountDTO>> addAccount(
            Authentication authentication,
            @Valid @RequestBody PinterestAccountRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        PinterestAccount account = pinterestAccountService.addAccount(
                userId,
                request.getPinterestUserId(),
                request.getUsername(),
                request.getAccessToken(),
                request.getRefreshToken(),
                java.time.LocalDateTime.now().plusDays(30),
                request.getBoardId(),
                request.getBoardName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(mapAccountToDTO(account), "Pinterest account added", 201));
    }

    @DeleteMapping("/pinterest-accounts/{accountId}")
    @Operation(summary = "Deactivate Pinterest account", description = "Deactivate a connected Pinterest account")
    public ResponseEntity<ApiResponse<Void>> deactivateAccount(
            Authentication authentication,
            @PathVariable UUID accountId) {
        UUID userId = (UUID) authentication.getPrincipal();
        pinterestAccountService.deactivateAccount(userId, accountId);
        return ResponseEntity.ok(ApiResponse.success(null, "Account deactivated", 200));
    }

    private UserProfileDTO mapUserToProfileDTO(User user) {
        return UserProfileDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .bio(user.getBio())
                .phoneNumber(user.getPhoneNumber())
                .profileImageUrl(user.getProfileImageUrl())
                .isActive(user.getIsActive())
                .isVerified(user.getIsVerified())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private PinterestAccountDTO mapAccountToDTO(PinterestAccount account) {
        return PinterestAccountDTO.builder()
                .id(account.getId())
                .pinterestUserId(account.getPinterestUserId())
                .username(account.getUsername())
                .boardId(account.getBoardId())
                .boardName(account.getBoardName())
                .isActive(account.getIsActive())
                .tokenExpiresAt(account.getTokenExpiresAt())
                .lastSyncedAt(account.getLastSyncedAt())
                .createdAt(account.getCreatedAt())
                .build();
    }
}
