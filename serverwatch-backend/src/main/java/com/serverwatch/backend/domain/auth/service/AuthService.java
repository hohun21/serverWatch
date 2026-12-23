package com.serverwatch.backend.domain.auth.service;

import com.serverwatch.backend.domain.auth.dto.LoginRequest;
import com.serverwatch.backend.domain.auth.dto.LoginResponse;
import com.serverwatch.backend.global.exception.BusinessException;
import com.serverwatch.backend.global.exception.ErrorCode;
import com.serverwatch.backend.global.security.jwt.JwtProperties;
import com.serverwatch.backend.global.security.jwt.JwtTokenProvider;
import com.serverwatch.backend.global.security.principal.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    // 주입
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public LoginResponse login(LoginRequest request){

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);
        // password 72자 보다 크면 발생하는 예외
        if(request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72 ){
            throw new BusinessException(
                    ErrorCode.INVALID_CREDENTIALS
            );
        }

        Authentication authentication;

        try {
            // authentication 객체 생성
            authentication =  authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.password()
                    )
            );
            // 객체 생성 실패 예외
        } catch (AuthenticationServiceException e) {
            throw e;
        } catch (AuthenticationException e) {
            throw new BusinessException(
                    ErrorCode.INVALID_CREDENTIALS
            );
        }
        // authentication 객체를 토대로
        // userDetail 객체 생성
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        // userdetail 객체로 access,refresh token 생성
        String accessToken =
                jwtTokenProvider.generateAccessToken(userDetails);

        String refreshToken =
                jwtTokenProvider.generateRefreshToken(userDetails);

        // 생성 후 rt db저장
        refreshTokenService.save(
                userDetails.getMember(),
                refreshToken
        );
        // 토큰 포함한 로그인 응답 정보 생성 후 반환.
        return new LoginResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtProperties.accessTokenExpiration() / 1000
        );
    }
}
