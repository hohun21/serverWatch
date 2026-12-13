package com.serverwatch.backend.global.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    // 직접 생성한 ErrorCode 클래스 주입
    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode){
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
