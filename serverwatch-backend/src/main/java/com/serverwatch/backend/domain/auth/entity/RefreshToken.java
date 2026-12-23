package com.serverwatch.backend.domain.auth.entity;

import com.serverwatch.backend.domain.member.entity.Member;
import com.serverwatch.backend.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "refresh_tokens",
        indexes = {
                @Index(
                        name = "idx_refresh_token_member",
                        columnList = "member_id"
                ),
                @Index (
                        name = "idx_refresh_token_expires_at",
                        columnList = "expires_at"
                )
        }
)
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long refreshTokenId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(nullable = false, unique = true, length = 36)
    private String tokenId;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant revokedAt;

    // 만료 여부
    public boolean isExpired() {
        return !expiresAt.isAfter(Instant.now());
    }

    // 폐기 여부
    public boolean isRevoked() {
        return revokedAt != null;
    }

    // 사용 가능 여부
    public boolean isValid() {
        return !isExpired() && !isRevoked();
    }

    // 토큰 폐기
    public void revoke() {
        if(!isRevoked()) {
            this.revokedAt = Instant.now();
        }
    }
}
