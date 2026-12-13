package com.serverwatch.backend.domain.member.service;

import com.serverwatch.backend.domain.member.dto.MemberResponse;
import com.serverwatch.backend.domain.member.dto.MemberSignupRequest;
import com.serverwatch.backend.domain.member.entity.Member;
import com.serverwatch.backend.domain.member.repository.MemberRepository;
import com.serverwatch.backend.global.exception.BusinessException;
import com.serverwatch.backend.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public MemberResponse signup(MemberSignupRequest request){

        String email = request.email().trim()
                .toLowerCase(Locale.ROOT);

        if(memberRepository.existsByEmail(email)){
            throw new BusinessException(
                    ErrorCode.DUPLICATE_EMAIL
            );
        }

        if(request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72){
            throw new BusinessException(
                    ErrorCode.INVALID_PASSWORD_LENGTH
            );
        }

        Member member = Member.builder()
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .name(request.name().trim())
                .build();

        Member savedMember = memberRepository.save(member);

        return toResponse(savedMember);
    }

    private MemberResponse toResponse(Member member){

        return new MemberResponse(
                member.getMemberId(),
                member.getEmail(),
                member.getName(),
                member.getRole(),
                member.getStatus(),
                member.getCreatedAt()
        );
    }
}
