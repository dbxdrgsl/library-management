package com.example.demo.aspect;

import com.example.demo.exception.BorrowingException;
import com.example.demo.policy.BorrowingPolicy;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.BorrowingRepository;
import com.example.demo.repository.MemberRepository;
import com.example.model.Book;
import com.example.model.Member;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// ===== LAB 3 | HOMEWORK / PRE-BORROW VALIDATION ASPECT: keep checks in separate cross-cutting advice. =====
@Aspect
@Component
// ===== LAB 3 | HOMEWORK / AOP ORDER: validation advice executes within the audit aspect's timing wrapper. =====
@Order(0)
public class BorrowingValidationAspect {
    private final MemberRepository members;
    private final BookRepository books;
    private final BorrowingRepository borrowings;
    private final BorrowingPolicy policy;

    // ===== LAB 3 | HOMEWORK / CONSTRUCTOR DI IN ASPECT: inject all repositories and pluggable BorrowingPolicy. =====
    public BorrowingValidationAspect(MemberRepository members, BookRepository books,
                                     BorrowingRepository borrowings, BorrowingPolicy policy) {
        this.members = members;
        this.books = books;
        this.borrowings = borrowings;
        this.policy = policy;
    }

    // ===== LAB 3 | HOMEWORK / BEFORE ADVICE: Spring AOP intercepts borrow(memberId, bookId) BEFORE service body. =====
    @Before("execution(* com.example.demo.service.BorrowingService.borrow(..)) && args(memberId, bookId)")
    public void validate(Long memberId, Long bookId) {
        // ===== LAB 3 | HOMEWORK / VALIDATE MEMBER EXISTS: missing member -> custom BorrowingException. =====
        Member member = members.findById(memberId)
                .orElseThrow(() -> new BorrowingException("Member not found: " + memberId));
        // ===== LAB 3 | HOMEWORK / VALIDATE BOOK EXISTS: missing book -> custom BorrowingException. =====
        Book book = books.findById(bookId)
                .orElseThrow(() -> new BorrowingException("Book not found: " + bookId));

        // ===== LAB 3 | HOMEWORK / VALIDATE BOOK AVAILABLE: reject already-borrowed copies. =====
        if (!book.isAvailable() || borrowings.findActiveByBookId(bookId).isPresent()) {
            throw new BorrowingException("Book is unavailable: " + book.getTitle());
        }

        // ===== LAB 3 | HOMEWORK / COUNT EXISTING LOANS: number of active loans for the requesting member. =====
        long activeCount = borrowings.countActiveByMemberId(memberId);
        // ===== LAB 3 | HOMEWORK / VALIDATE BORROWING LIMIT: use injected strategy; reject at/over its limit. =====
        if (!policy.canBorrow(member, activeCount)) {
            throw new BorrowingException("Borrowing limit reached for " + member.getName()
                    + " (" + activeCount + "/" + policy.maximumBooks(member) + ")");
        }
    }
}
