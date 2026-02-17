package com.baithak.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown for unauthorized access attempts.
 */
public class UnauthorizedException extends BusinessException {

    public UnauthorizedException(String message) {
        super(message, "Unauthorized", HttpStatus.UNAUTHORIZED);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
