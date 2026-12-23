package com.serverwatch.backend.global.security.jwt;

import com.serverwatch.backend.global.security.principal.CustomUserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;

    public JwtTokenProvider(JwtProperties jwtProperties) {

        this.jwtProperties = jwtProperties;

        byte[] keyBytes = Decoders.BASE64.decode(
                jwtProperties.secret()
        );

        if(keyBytes.length < 64) {
            throw new IllegalArgumentException(
                    "JWT Secret Key must be at least 64 bytes"
            );
        }

        if(jwtProperties.accessTokenExpiration() <= 0
        || jwtProperties.refreshTokenExpiration() <= 0) {
            throw new IllegalArgumentException(
                    "JWT expiration must be positive"
            );
        }

        this.secretKey = Keys.hmacShaKeyFor(keyBytes);

    }

    // Access Token 발급
    public String generateAccessToken(
            CustomUserDetails userDetails
    ) {
        return generateToken(
                userDetails,
                TokenType.ACCESS,
                jwtProperties.accessTokenExpiration()
        );
    }

    // Refresh Token 발급
    public String generateRefreshToken(
            CustomUserDetails userDetails
    ) {
        return generateToken(
                userDetails,
                TokenType.REFRESH,
                jwtProperties.refreshTokenExpiration()
        );
    }

    // 공통 토큰 생성
    private String generateToken(
            CustomUserDetails userDetails,
            TokenType tokenType,
            long expiration
    ) {
        Instant now = Instant.now();

        var builder = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(
                        userDetails.getMemberId().toString()
                )
                .claim("tokenType", tokenType.name())
                .issuedAt(Date.from(now))
                .expiration(
                        Date.from(now.plusMillis(expiration))
                );
        if (tokenType == TokenType.ACCESS){
            builder.claim(
                    "role",
                    userDetails.getMember().getRole().name()
            );
        }
        return builder.signWith(secretKey,Jwts.SIG.HS512).compact();
    }

    // 토큰 파싱 및 서명, 만료시간 검증
    private Claims parseClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

    }

    // 토큰 유효성 및 종류 검증
    public boolean validateToken(
            String token,
            TokenType expectedType
    ) {

        try {

            Claims claims = parseClaims(token);

            return expectedType.name().equals(
                    claims.get("tokenType", String.class)
            );
        } catch (JwtException | IllegalArgumentException e){
            return false;
        }

    }

    // 회원 ID 추출
    public Long getMemberId(String token){

        return Long.valueOf(
                parseClaims(token).getSubject()
        );

    }

    // 회원 권한 추출
    public String getRole(String token){

        return parseClaims(token)
                .get("role", String.class);

    }

    // 토큰 종류 추출
    public TokenType getTokenType(String token){

        return TokenType.valueOf(
                parseClaims(token)
                        .get("tokentType", String.class)
        );

    }

    // 토큰 고유 ID 추출
    public String getTokenId(String token) {

        return parseClaims(token).getId();

    }

    // 토큰 만료시간 추출
    public Instant getExpiration(String token) {

        return parseClaims(token)
                .getExpiration()
                .toInstant();

    }

}
