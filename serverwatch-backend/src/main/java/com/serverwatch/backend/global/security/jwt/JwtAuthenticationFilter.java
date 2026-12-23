package com.serverwatch.backend.global.security.jwt;

import com.serverwatch.backend.domain.member.entity.Member;
import com.serverwatch.backend.domain.member.repository.MemberRepository;
import com.serverwatch.backend.global.security.CustomAuthenticationEntryPoint;
import com.serverwatch.backend.global.security.principal.CustomUserDetails;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final MemberRepository memberRepository;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;

    @Override
    public void doFilterInternal(HttpServletRequest request,
                         HttpServletResponse response,
                         FilterChain filterChain)
            throws ServletException, IOException {

        String token = resolveToken(request);

        // JWT가 없는 경우 다음 필터로 이동
        if(token == null) {
            filterChain.doFilter(request,response);
            return;
        }

        // JWT 유효성 및 Access Token 여부 검증
        if(!jwtTokenProvider.validateToken(token, TokenType.ACCESS)){
            rejectRequest(request,response);
            return;
        }

        Long memberId;

        try {
            memberId = jwtTokenProvider.getMemberId(token);
        } catch(io.jsonwebtoken.JwtException | IllegalArgumentException e) {
            rejectRequest(request,response);
            return;
        }

        // DB에서 회원 조회
        Member member = memberRepository.findById(memberId)
                .orElse(null);

        if(member == null) {
            rejectRequest(request, response);
            return;
        }

        CustomUserDetails userDetails =
                new CustomUserDetails(member);

        // 계정 상태 검증
        if(!userDetails.isEnabled()
            || !userDetails.isAccountNonLocked()
            || !userDetails.isAccountNonExpired()
            || !userDetails.isCredentialsNonExpired()) {

            rejectRequest(request, response);
            return;
        }

        // 인증 객체 생성
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        authentication.setDetails(
                new WebAuthenticationDetailsSource()
                        .buildDetails(request)
        );

        // SecurityContest에 인증 정보 등록
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);
        // 다음 필터로 이동.
        filterChain.doFilter(request, response);

    }

    private void rejectRequest(HttpServletRequest request
            , HttpServletResponse response) throws ServletException, IOException {

        SecurityContextHolder.clearContext();

        authenticationEntryPoint.commence(
                request,
                response,
                new BadCredentialsException(
                        "유효하지 않은 인증 정보입니다."
                )
        );
    }

    private String resolveToken(HttpServletRequest request) {

        String bearerToken = request.getHeader("Authorization");

        if(bearerToken != null &&
            bearerToken.startsWith("Bearer ")) {

            return bearerToken.substring(7);
        }
        return null;
    }
}
