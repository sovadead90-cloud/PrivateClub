package com.example.controller;

import com.example.exception.InvalidSecretCodeException;
import com.example.exception.MemberNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MemberNotFoundException.class)
    public ResponseEntity<Map<String,String>> handleMemberNotFound(MemberNotFoundException ex) {
        return  ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }
    @ExceptionHandler(InvalidSecretCodeException.class)
    public ResponseEntity<Map<String, String>> handleInvalidSecretCode(InvalidSecretCodeException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN) // статус 403
                .body(Map.of("error", ex.getMessage()));
    }
}

