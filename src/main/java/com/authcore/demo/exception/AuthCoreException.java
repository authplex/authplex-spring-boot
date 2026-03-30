package com.authcore.demo.exception;

import org.springframework.http.HttpStatus;

public class AuthCoreException extends RuntimeException {

    private final HttpStatus status;

    public AuthCoreException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
