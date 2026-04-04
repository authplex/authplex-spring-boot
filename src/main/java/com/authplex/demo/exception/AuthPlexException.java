package com.authplex.demo.exception;

import org.springframework.http.HttpStatus;

public class AuthPlexException extends RuntimeException {

    private final HttpStatus status;

    public AuthPlexException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
