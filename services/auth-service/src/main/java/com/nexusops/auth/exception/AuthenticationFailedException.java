package com.nexusops.auth.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when authentication fails due to bad credentials, deactivated accounts, etc. (HTTP 401).
 */
public class AuthenticationFailedException extends BaseException {

    public AuthenticationFailedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
