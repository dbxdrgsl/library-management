package com.example.demo.controller;

import com.example.demo.exception.BorrowingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

// ===== LAB 3 | HOMEWORK / API ERROR REPORTING: translate custom domain errors into clear JSON replies. =====
@RestControllerAdvice
public class BorrowingExceptionHandler {
    // ===== LAB 3 | HOMEWORK / CUSTOM EXCEPTION RESPONSE: return HTTP 409 and error message; AOP has already logged the failure. =====
    @ExceptionHandler(BorrowingException.class)
    public ResponseEntity<Map<String, String>> onBorrowingException(BorrowingException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
    }
}
