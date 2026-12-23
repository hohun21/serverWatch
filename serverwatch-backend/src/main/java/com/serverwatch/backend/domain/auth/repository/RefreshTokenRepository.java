package com.serverwatch.backend.domain.auth.repository;

import com.serverwatch.backend.domain.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository
    extends JpaRepository<RefreshToken,Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    Optional<RefreshToken> findByTokenId(String tokenId);

    List<RefreshToken> findAllByMember_MemberIdAndRevokedAtIsNull(
            Long memberId
    );

    long deleteByExpiresAtBefore(Instant expiresAt);
}
