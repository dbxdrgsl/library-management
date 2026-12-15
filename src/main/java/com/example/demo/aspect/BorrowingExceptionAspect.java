package com.example.demo.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// ===== LAB 3 | HOMEWORK / EXCEPTION LOGGING ASPECT: separate cross-cutting failure reporting. =====
@Aspect
@Component
@Order(1)
public class BorrowingExceptionAspect {
    private static final Logger log = LoggerFactory.getLogger(BorrowingExceptionAspect.class);

    // ===== LAB 3 | HOMEWORK / AFTER-THROWING ADVICE: intercept exceptions from borrow or returnBook. =====
    @AfterThrowing(
        pointcut = "execution(* com.example.demo.service.BorrowingService.borrow(..)) || execution(* com.example.demo.service.BorrowingService.returnBook(..))",
        throwing = "exception")
    // ===== LAB 3 | HOMEWORK / FAILURE DETAILS: log failed operation name and exception message; propagate original error. =====
    public void logException(JoinPoint call, Throwable exception) {
        log.error("Failed operation={} error={}",
                call.getSignature().getName(), exception.getMessage());
    }
}
