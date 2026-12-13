package com.serverwatch.backend.domain.member.controller;

import com.serverwatch.backend.domain.member.dto.MemberResponse;
import com.serverwatch.backend.domain.member.dto.MemberSignupRequest;
import com.serverwatch.backend.domain.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class MemberController {

    // 서비스 주입
    private final MemberService memberService;

    @PostMapping("/signup")
    public ResponseEntity<MemberResponse> signup(@Valid @RequestBody MemberSignupRequest request){
        // 회원가입 시 MemberSignupRequest로 데이터 받으면 MemberResponse로 반환
        return ResponseEntity.status(HttpStatus.OK).body(memberService.signup(request));
    }

}
