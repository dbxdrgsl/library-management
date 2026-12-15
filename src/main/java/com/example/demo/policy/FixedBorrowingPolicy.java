package com.example.demo.policy;

import com.example.model.Member;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

// ===== LAB 3 | HOMEWORK / DEFAULT FIXED POLICY: activate this implementation for library.policy=fixed or if unset. =====
@Component
@ConditionalOnProperty(prefix = "library", name = "policy", havingValue = "fixed", matchIfMissing = true)
public class FixedBorrowingPolicy implements BorrowingPolicy {
    private final int limit;

    // ===== LAB 3 | HOMEWORK / CONFIGURATION INJECTION: library.fixed-limit controls the universal maximum (default 2). =====
    public FixedBorrowingPolicy(@Value("${library.fixed-limit:2}") int limit) {
        if (limit < 1) throw new IllegalArgumentException("library.fixed-limit must be positive");
        this.limit = limit;
    }

    @Override
    // ===== LAB 3 | HOMEWORK / FIXED-LIMIT RULE: ignore role and return the same limit for every member. =====
    public int maximumBooks(Member member) {
        return limit;
    }
}
