package com.pinterest.automation.service;

import com.pinterest.automation.entity.PinterestAccount;
import com.pinterest.automation.exception.ResourceNotFoundException;
import com.pinterest.automation.repository.PinterestAccountRepository;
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
public class PinterestAccountService {

    private final PinterestAccountRepository accountRepository;
    private final UserRepository userRepository;

    public PinterestAccountService(PinterestAccountRepository accountRepository,
                                  UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PinterestAccount addAccount(UUID userId, String pinterestUserId, String username,
                                      String accessToken, String refreshToken, 
                                      LocalDateTime tokenExpiresAt, String boardId, String boardName) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        PinterestAccount account = PinterestAccount.builder()
                .user(user)
                .pinterestUserId(pinterestUserId)
                .username(username)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenExpiresAt(tokenExpiresAt)
                .boardId(boardId)
                .boardName(boardName)
                .isActive(true)
                .build();

        account = accountRepository.save(account);
        log.info("Pinterest account added for user: {}, Account: {}", userId, username);
        return account;
    }

    public Page<PinterestAccount> getUserAccounts(UUID userId, Pageable pageable) {
        userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return accountRepository.findByUserId(userId, pageable);
    }

    public List<PinterestAccount> getActiveAccounts(UUID userId) {
        userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return accountRepository.findByUserIdAndIsActive(userId, true);
    }

    @Transactional
    public void deactivateAccount(UUID userId, UUID accountId) {
        PinterestAccount account = accountRepository.findByUserIdAndId(userId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Pinterest account not found"));

        account.setIsActive(false);
        accountRepository.save(account);
        log.info("Pinterest account deactivated: {}", accountId);
    }

    @Transactional
    public void updateTokens(UUID accountId, String accessToken, String refreshToken, LocalDateTime expiresAt) {
        PinterestAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Pinterest account not found"));

        account.setAccessToken(accessToken);
        account.setRefreshToken(refreshToken);
        account.setTokenExpiresAt(expiresAt);
        accountRepository.save(account);
        log.info("Pinterest account tokens updated: {}", accountId);
    }

    @Transactional
    public void updateLastSyncedAt(UUID accountId) {
        PinterestAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Pinterest account not found"));

        account.setLastSyncedAt(LocalDateTime.now());
        accountRepository.save(account);
    }
}
