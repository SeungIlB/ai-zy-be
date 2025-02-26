package com.elice.ai_zy.global.exception;

import com.elice.ai_zy.global.dto.ErrorResponseDTO;
import lombok.Getter;

@Getter
public class CustomException extends RuntimeException {
    private final ErrorType errorType;

    public CustomException(ErrorType errorType) {
        super(errorType.getMessage());
        this.errorType = errorType;
    }

    public ErrorResponseDTO toErrorResponse() {
        return new ErrorResponseDTO(this.errorType.getCode(), this.errorType.getMessage());
    }
}