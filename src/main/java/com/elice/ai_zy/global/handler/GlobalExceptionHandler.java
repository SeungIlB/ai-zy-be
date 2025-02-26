package com.elice.ai_zy.global.handler;

import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.dto.ErrorResponseDTO;
import com.elice.ai_zy.global.exception.ProjectValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.FieldError;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentNotValidException(
            HttpRequestMethodNotSupportedException ex) {
        HttpStatus httpStatus = (HttpStatus) ex.getStatusCode();
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(httpStatus, ex.getMessage());
        return ResponseEntity.status(httpStatus).body(errorResponse);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentNotValidException(
            IllegalArgumentException ex) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(httpStatus, ex.getMessage());
        return ResponseEntity.status(httpStatus).body(errorResponse);
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodNullPointerException(
            NullPointerException ex) {
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(httpStatus, "Null value encountered: " + ex.getMessage());
        return ResponseEntity.status(httpStatus).body(errorResponse);
    }



    @ExceptionHandler(ProjectValidationException.class)
    public ResponseEntity<Map<String, String>> handleProjectValidationException(
            ProjectValidationException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(errors);
    }

    // CustomException을 처리하는 메서드
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorResponseDTO> handleCustomException(CustomException ex) {
        ErrorResponseDTO errorResponse = ex.toErrorResponse();
        HttpStatus httpStatus = extractHttpStatus(errorResponse.getErrorType());
        return ResponseEntity.status(httpStatus).body(errorResponse);
    }

    private HttpStatus extractHttpStatus(HttpStatus errorType) {
        return errorType;
    }
}