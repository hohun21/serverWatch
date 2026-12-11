package com.serverwatch.backend.domain.member.dto;

import com.serverwatch.backend.domain.member.entity.MemberRole;
import com.serverwatch.backend.domain.member.entity.MemberStatus;

import java.time.Instant;

public record MemberResponse (

        Long memberId,
        String email,
        String name,
        MemberRole role,
        MemberStatus status,
        Instant createdAt
){}
