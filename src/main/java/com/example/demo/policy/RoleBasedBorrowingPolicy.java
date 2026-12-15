package com.example.demo.policy;

import com.example.model.Member;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

// ===== LAB 3 | HOMEWORK / ROLE POLICY: Spring creates this bean only for library.policy=role. =====
@Component
@ConditionalOnProperty(prefix = "library", name = "policy", havingValue = "role")
public class RoleBasedBorrowingPolicy implements BorrowingPolicy {
    private final int studentLimit;
    private final int regularLimit;
    private final int premiumLimit;

    // ===== LAB 3 | HOMEWORK / CONFIGURATION INJECTION: inject student/regular/premium limits from application.yaml. =====
    public RoleBasedBorrowingPolicy(
            @Value("${library.role-limits.student:2}") int studentLimit,
            @Value("${library.role-limits.regular:3}") int regularLimit,
            @Value("${library.role-limits.premium:5}") int premiumLimit) {
        if (studentLimit < 1 || regularLimit < 1 || premiumLimit < 1)
            throw new IllegalArgumentException("Role limits must be positive");
        this.studentLimit = studentLimit;
        this.regularLimit = regularLimit;
        this.premiumLimit = premiumLimit;
    }

    @Override
    // ===== LAB 3 | HOMEWORK / ROLE LIMIT: choose the limit using the member's STUDENT, REGULAR or PREMIUM role. =====
    public int maximumBooks(Member member) {
        return switch (member.getRole()) {
            case STUDENT -> studentLimit;
            case REGULAR -> regularLimit;
            case PREMIUM -> premiumLimit;
        };
    }
}
