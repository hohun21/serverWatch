package com.serverwatch.backend.domain.auth.service;

import com.serverwatch.backend.domain.auth.entity.RefreshToken;
import com.serverwatch.backend.domain.auth.repository.RefreshTokenRepository;
import com.serverwatch.backend.domain.member.entity.Member;
import com.serverwatch.backend.global.security.jwt.JwtTokenProvider;
import com.serverwatch.backend.global.security.jwt.TokenHasher;
import com.serverwatch.backend.global.security.jwt.TokenType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)

public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenHasher tokenHasher;

    // rt insert
    @Transactional
    public void save(Member member, String token) {

        // rt 유효성 검사
        if(!jwtTokenProvider.validateToken(
                token,
                TokenType.REFRESH
        )) {
            throw new IllegalArgumentException(
                    "유효하지 않은 Refresh Token 입니다."
            );
        }

        // token이 가지고 있는 회원정보가 db에 존재하는 회원인지
        if(!member.getMemberId().equals(
                jwtTokenProvider.getMemberId(token)
        )) {
            throw new IllegalArgumentException(
                    "토큰 소유자가 일치하지 않습니다."
            );
        }

        // 토큰 유효성 검사와 회원일치 통과 시 저장
        RefreshToken refreshToken = RefreshToken.builder()
                .member(member)
                .tokenHash(tokenHasher.hash(token))
                .tokenId(jwtTokenProvider.getTokenId(token))
                .expiresAt(jwtTokenProvider.getExpiration(token))
                .build();

        // 저장
        refreshTokenRepository.save(refreshToken);
    }
}
