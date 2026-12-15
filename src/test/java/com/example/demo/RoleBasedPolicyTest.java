package com.example.demo;

import com.example.demo.policy.BorrowingPolicy;
import com.example.demo.policy.RoleBasedBorrowingPolicy;
import com.example.demo.repository.MemberRepository;
import com.example.demo.service.BorrowingService;
import com.example.demo.exception.BorrowingException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

// ===== LAB 3 | HOMEWORK / SPRING POLICY SWITCH: config selects RoleBasedBorrowingPolicy, no service change. =====
@SpringBootTest(properties = "library.policy=role")
class RoleBasedPolicyTest {
    @Autowired BorrowingPolicy policy;
    @Autowired MemberRepository members;
    @Autowired BorrowingService service;

    @Test
    // ===== LAB 3 | HOMEWORK / ROLE RULE TEST: STUDENT 2, REGULAR 3, PREMIUM 5; enforce student limit. =====
    void rolePolicyIsInjectedAndLimitsDiffer() {
        assertInstanceOf(RoleBasedBorrowingPolicy.class, policy);
        assertEquals(2, policy.maximumBooks(members.findById(1L).orElseThrow()));
        assertEquals(3, policy.maximumBooks(members.findById(2L).orElseThrow()));
        assertEquals(5, policy.maximumBooks(members.findById(3L).orElseThrow()));
        service.borrow(1L, 1L);
        service.borrow(1L, 2L);
        assertThrows(BorrowingException.class, () -> service.borrow(1L, 3L));
    }
}
