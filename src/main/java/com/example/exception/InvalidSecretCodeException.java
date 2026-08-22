package com.example.exception;

public class InvalidSecretCodeException extends RuntimeException {
    public InvalidSecretCodeException(String message) {
        super(message);
    }
}
