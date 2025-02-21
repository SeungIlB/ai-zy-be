package com.elice.ai_zy.global.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ExceptionHandlerUtil {

    private ExceptionHandlerUtil() {
        throw new IllegalStateException("Utility class");
    }

    public static RuntimeException logAndThrow(String message, ErrorType errorType) {
        log.error(message);
        return new CustomException(errorType);
    }
}

