package com.serverwatch.backend.global.exception;

public record ErrorResponse (

        int status, // 직접 사용자에게 제공할 상태코드
        String code, // 예외 이름
        String message // 예외를 발생시킬 때 전송할 메시지
){
    public static ErrorResponse of(ErrorCode errorCode){
        return new ErrorResponse(
                errorCode.getStatus().value(),
                errorCode.name(),
                errorCode.getMessage()
        );
    }
}
