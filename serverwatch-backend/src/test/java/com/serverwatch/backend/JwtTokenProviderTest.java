package com.serverwatch.backend;


import com.serverwatch.backend.domain.member.entity.Member;
import com.serverwatch.backend.domain.member.entity.MemberRole;
import com.serverwatch.backend.global.security.jwt.JwtProperties;
import com.serverwatch.backend.global.security.jwt.JwtTokenProvider;
import com.serverwatch.backend.global.security.jwt.TokenType;
import com.serverwatch.backend.global.security.principal.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

public class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {

        byte[] key = new byte[64];

        new SecureRandom().nextBytes(key);

        String secret = Base64.getEncoder().encodeToString(key);

        JwtProperties properties = new JwtProperties(
                secret,
                1800000L,
                604800000L
        );

        jwtTokenProvider = new JwtTokenProvider(properties);

        Member member = Member.builder()
                .memberId(1L)
                .email("test@serverwatch.com")
                .password("unused-test-password")
                .name("테스트회원")
                .role(MemberRole.USER)
                .build();

        userDetails = new CustomUserDetails(member);
    }
    @Test
    void accessTokenTest() {

        String token = jwtTokenProvider.generateAccessToken(userDetails);

        assertNotNull(token);

        assertTrue(
                jwtTokenProvider.validateToken(
                        token,
                        TokenType.ACCESS
                )
        );

        assertEquals(
                1L,
                jwtTokenProvider.getMemberId(token)
        );

        assertEquals(
                "USER",
                jwtTokenProvider.getRole(token)
        );
    }

    @Test
    void refreshTokenTest() {

        String token = jwtTokenProvider.generateRefreshToken(userDetails);

        assertTrue(
                jwtTokenProvider.validateToken(
                        token,
                        TokenType.REFRESH
                )
        );

        assertFalse(
                jwtTokenProvider.validateToken(
                        token,
                        TokenType.ACCESS
                )
        );
    }

    @Test
    void invalidTokenTest() {
        assertFalse(
                jwtTokenProvider.validateToken(
                        "invalid-token",
                        TokenType.ACCESS
                )
        );
    }

    @Test
    void uniqueTokenIdTest() {

        String first = jwtTokenProvider
                .generateAccessToken(userDetails);

        String second = jwtTokenProvider
                .generateAccessToken(userDetails);

        assertNotEquals(
                jwtTokenProvider.getTokenId(first),
                jwtTokenProvider.getTokenId(second)
        );
    }
}
