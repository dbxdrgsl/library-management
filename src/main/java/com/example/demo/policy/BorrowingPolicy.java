package com.example.demo.policy;

import com.example.model.Member;

// ===== LAB 3 | HOMEWORK / PLUGGABLE POLICY: service depends on this interface, never a concrete implementation. =====
public interface BorrowingPolicy {
    // ===== LAB 3 | HOMEWORK / LIMIT CONTRACT: each strategy computes the maximum allowed books for a member. =====
    int maximumBooks(Member member);

    // ===== LAB 3 | HOMEWORK / PERMISSION CHECK: a loan is allowed only while the active count is below the selected limit. =====
    default boolean canBorrow(Member member, long currentlyBorrowed) {
        return currentlyBorrowed < maximumBooks(member);
    }
}
