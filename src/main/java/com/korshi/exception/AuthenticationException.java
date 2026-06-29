package com.korshi.exception;

/** Thrown on invalid credentials or when a blocked user attempts to log in. */
public class AuthenticationException extends RuntimeException {

    public AuthenticationException(String message) {
        super(message);
    }
}
