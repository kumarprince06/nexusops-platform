package com.nexusops.auth.exception;

import org.springframework.http.HttpStatus;

/**
 * Base exception class carrying HTTP status information for domain exception handling.
 */
public abstract class BaseException extends RuntimeException {

    private final HttpStatus status;

    protected BaseException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
