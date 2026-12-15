package com.example.demo.exception;

// ===== LAB 3 | HOMEWORK / CUSTOM EXCEPTION: invalid member, unavailable book or limit reached. =====
public class BorrowingException extends RuntimeException {
    public BorrowingException(String message) {
        super(message);
    }
}
