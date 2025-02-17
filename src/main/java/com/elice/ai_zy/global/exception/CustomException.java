package com.elice.ai_zy.global.exception;

import lombok.Getter;

@Getter
public class CustomException extends RuntimeException {
    private final ErrorType errorType;

    public CustomException(ErrorType errorType) {
        this.errorType = errorType;
    }

    // ErrorResponseDTO 생성
    public ErrorResponseDTO toErrorResponse() {
        return new ErrorResponseDTO(this.errorType.getCode(), this.errorType.getMessage());
    }
}
