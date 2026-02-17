package com.baithak.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;

/**
 * Base business exception for application-specific errors.
 */
@Getter
public class BusinessException extends RuntimeException {

    @NonNull
    private final HttpStatus status;
    private final String error;

    public BusinessException(String message) {
        super(message);
        this.status = HttpStatus.BAD_REQUEST;
        this.error = "Business Error";
    }

    public BusinessException(String message, @NonNull HttpStatus status) {
        super(message);
        this.status = status;
        this.error = status.getReasonPhrase();
    }

    public BusinessException(String message, String error, @NonNull HttpStatus status) {
        super(message);
        this.status = status;
        this.error = error;
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.status = HttpStatus.BAD_REQUEST;
        this.error = "Business Error";
    }

    public BusinessException(@NonNull HttpStatus status, String error, String message) {
        super(message);
        this.status = status;
        this.error = error;
    }
}
