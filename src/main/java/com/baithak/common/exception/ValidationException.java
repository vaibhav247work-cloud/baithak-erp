package com.baithak.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown for validation failures.
 */
public class ValidationException extends BusinessException {

    public ValidationException(String message) {
        super(message, "Validation Error", HttpStatus.BAD_REQUEST);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
