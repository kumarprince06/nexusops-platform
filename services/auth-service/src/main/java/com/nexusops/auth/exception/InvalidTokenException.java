package com.nexusops.auth.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a token is invalid, expired, or malformed (HTTP 401).
 */
public class InvalidTokenException extends BaseException {

    public InvalidTokenException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
