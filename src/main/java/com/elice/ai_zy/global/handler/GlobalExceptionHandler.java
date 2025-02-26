package com.elice.ai_zy.global.handler;

import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.dto.ErrorResponseDTO;
import com.elice.ai_zy.global.exception.ProjectValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.FieldError;
import org.springframework.web.client.ResourceAccessException;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        log.error("MethodArgumentNotValidException 발생: {}", ex.getMessage(), ex);
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponseDTO> handleRuntimeException(RuntimeException ex) {
        log.error("RuntimeException 발생: {}", ex.getMessage(), ex);
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        ErrorResponseDTO response = new ErrorResponseDTO(httpStatus, "서버 내부 오류가 발생했습니다.");
        return ResponseEntity.status(httpStatus).body(response);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentNotValidException(
            HttpRequestMethodNotSupportedException ex) {
        log.error("HttpRequestMethodNotSupportedException 발생: {}", ex.getMessage(), ex);
        HttpStatus httpStatus = (HttpStatus) ex.getStatusCode();
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(httpStatus, ex.getMessage());
        return ResponseEntity.status(httpStatus).body(errorResponse);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentNotValidException(
            IllegalArgumentException ex) {
        log.error("IllegalArgumentException 발생: {}", ex.getMessage(), ex);
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(httpStatus, "잘못된 요청 값이 입력되었습니다.");
        return ResponseEntity.status(httpStatus).body(errorResponse);
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodNullPointerException(
            NullPointerException ex) {
        log.error("NullPointerException 발생: {}", ex.getMessage(), ex);
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(httpStatus, "처리 중 잘못된 값이 사용되었습니다.");
        return ResponseEntity.status(httpStatus).body(errorResponse);
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ErrorResponseDTO> handleResourceAccessException(
            ResourceAccessException ex) {
        log.error("ResourceAccessException 발생: {}", ex.getMessage(), ex);
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(httpStatus, "서비스에 일시적으로 접속할 수 없습니다. 나중에 다시 시도해 주세요.");
        return ResponseEntity.status(httpStatus).body(errorResponse);
    }


    @ExceptionHandler(ProjectValidationException.class)
    public ResponseEntity<Map<String, String>> handleProjectValidationException(
            ProjectValidationException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(errors);
    }


    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorResponseDTO> handleCustomException(CustomException ex) {
        log.error("CustomException 발생: {}", ex.getMessage(), ex);
        ErrorResponseDTO errorResponse = ex.toErrorResponse();
        HttpStatus httpStatus = extractHttpStatus(errorResponse.getErrorType());
        return ResponseEntity.status(httpStatus).body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleException(Exception ex) {
        log.error("예기치 못한 예외 발생: {}", ex.getMessage(), ex);
        ErrorResponseDTO response = new ErrorResponseDTO(HttpStatus.INTERNAL_SERVER_ERROR, "알 수 없는 오류가 발생했습니다. 관리자에게 문의하세요.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    private HttpStatus extractHttpStatus(HttpStatus errorType) {
        return errorType;
    }
}