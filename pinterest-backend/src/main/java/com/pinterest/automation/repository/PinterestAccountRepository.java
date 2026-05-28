package com.pinterest.automation.repository;

import com.pinterest.automation.entity.PinterestAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PinterestAccountRepository extends JpaRepository<PinterestAccount, UUID> {
    List<PinterestAccount> findByUserId(UUID userId);

    Page<PinterestAccount> findByUserId(UUID userId, Pageable pageable);

    Optional<PinterestAccount> findByAccessToken(String accessToken);

    Optional<PinterestAccount> findByUserIdAndId(UUID userId, UUID accountId);

    List<PinterestAccount> findByUserIdAndIsActive(UUID userId, Boolean isActive);

    boolean existsByAccessToken(String accessToken);
}
