package com.elice.ai_zy.global.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public class ErrorResponseDTO {
    private HttpStatus errorType;
    private String message;
}
