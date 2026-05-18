package com.nexusops.auth.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a resource already exists (HTTP 409).
 */
public class DuplicateResourceException extends BaseException {

    public DuplicateResourceException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
