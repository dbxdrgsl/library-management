package com.example.demo;

import com.example.demo.di.InjectionDemo;
import com.example.demo.event.BorrowingThresholdEvent;
import com.example.demo.exception.BorrowingException;
import com.example.demo.policy.BorrowingPolicy;
import com.example.demo.policy.FixedBorrowingPolicy;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.BorrowingRepository;
import com.example.demo.service.BorrowingService;
import com.example.model.Borrowing;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// ===== LAB 3 | HOMEWORK / FIXED POLICY TEST CONFIG: override runtime properties for a predictable test. =====
@SpringBootTest(properties = {"library.policy=fixed", "library.fixed-limit=2", "library.event-threshold=1"})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
// ===== LAB 3 | HOMEWORK / EVENT TESTING: record Spring events so the threshold emission can be asserted. =====
@RecordApplicationEvents
class LibraryFlowTest {
    @Autowired BorrowingService service;
    @Autowired BorrowingRepository borrowings;
    @Autowired BookRepository books;
    @Autowired BorrowingPolicy policy;
    @Autowired InjectionDemo injectionDemo;
    @Autowired ApplicationEvents applicationEvents;

    @Test
    // ===== LAB 3 | COMPULSORY / INJECTION ORDER TEST: assert the trace observed in this Spring instance. =====
    void demonstratedInjectionOrder() {
        assertEquals(List.of("1 constructor", "2 field (verified before setter)",
                "3 setter", "4 method"), injectionDemo.getObservedSequence());
    }

    @Test
    // ===== LAB 3 | HOMEWORK / BORROW-RETURN TEST: check fixed strategy, availability, active count and double-return rejection. =====
    void fixedPolicyBorrowAndReturn() {
        assertInstanceOf(FixedBorrowingPolicy.class, policy);
        Borrowing loan = service.borrow(1L, 1L);
        assertEquals(1, borrowings.countActiveByMemberId(1L));
        assertFalse(books.findById(1L).orElseThrow().isAvailable());

        // ===== LAB 3 | HOMEWORK / PRE-BORROW ASPECT TEST: unavailable book must throw custom exception. =====
        assertThrows(BorrowingException.class, () -> service.borrow(2L, 1L));
        Borrowing returned = service.returnBook(loan.getId());
        assertNotNull(returned.getReturnedAt());
        assertEquals(0, borrowings.countActiveByMemberId(1L));
        assertTrue(books.findById(1L).orElseThrow().isAvailable());
        assertThrows(BorrowingException.class, () -> service.returnBook(loan.getId()));
    }

    @Test
    // ===== LAB 3 | HOMEWORK / REJECTION TESTS: missing member, missing book and limit reached must throw. =====
    void validatesMemberAndBorrowingLimit() {
        assertThrows(BorrowingException.class, () -> service.borrow(999L, 1L));
        assertThrows(BorrowingException.class, () -> service.borrow(1L, 999L));
        service.borrow(1L, 1L);
        service.borrow(1L, 2L);
        assertThrows(BorrowingException.class, () -> service.borrow(1L, 3L));
        assertEquals(2, borrowings.countActiveByMemberId(1L));
        // ===== LAB 3 | HOMEWORK / EVENT TEST: borrowing more than threshold must publish one threshold event. =====
        assertEquals(1, applicationEvents.stream(BorrowingThresholdEvent.class).count());
    }
}
