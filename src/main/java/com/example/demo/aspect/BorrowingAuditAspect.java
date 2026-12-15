package com.example.demo.aspect;

import com.example.demo.repository.*;
import com.example.model.Borrowing;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// ===== LAB 3 | HOMEWORK / TIMING-AND-IDENTITY AOP ASPECT: logs borrow AND return calls. =====
@Aspect
@Component
// ===== LAB 3 | HOMEWORK / AUDIT WRAPPER: outer advice includes validation + actual operation in measured time. =====
@Order(2)
public class BorrowingAuditAspect {
    private static final Logger log = LoggerFactory.getLogger(BorrowingAuditAspect.class);
    private final MemberRepository members;
    private final BookRepository books;
    private final BorrowingRepository borrowings;

    // ===== LAB 3 | HOMEWORK / CONSTRUCTOR INJECTION: repositories resolve member and book names for logging. =====
    public BorrowingAuditAspect(MemberRepository members, BookRepository books,
                                BorrowingRepository borrowings) {
        this.members = members;
        this.books = books;
        this.borrowings = borrowings;
    }

    // ===== LAB 3 | HOMEWORK / AROUND ADVICE: intercept EVERY borrow/return, then call proceed() exactly once. =====
    @Around("execution(* com.example.demo.service.BorrowingService.borrow(..)) || execution(* com.example.demo.service.BorrowingService.returnBook(..))")
    public Object audit(ProceedingJoinPoint call) throws Throwable {
        // ===== LAB 3 | HOMEWORK / LOG METHOD NAME: capture borrow or returnBook from the intercepted join point. =====
        String operation = call.getSignature().getName();
        Long memberId = null, bookId = null;
        // ===== LAB 3 | HOMEWORK / BORROW ARGUMENTS: request directly contains memberId and bookId. =====
        if (operation.equals("borrow")) {
            memberId = (Long) call.getArgs()[0];
            bookId = (Long) call.getArgs()[1];
        } else {
            // ===== LAB 3 | HOMEWORK / RETURN ARGUMENTS: returnBook has only loan ID, so look up member/book IDs. =====
            Borrowing loan = borrowings.findById((Long) call.getArgs()[0]).orElse(null);
            if (loan != null) {
                memberId = loan.getMemberId();
                bookId = loan.getBookId();
            }
        }
        // ===== LAB 3 | HOMEWORK / LOG MEMBER NAME: resolve human-readable member name, falling back to unknown. =====
        String member = memberId == null ? "unknown" : members.findById(memberId).map(m -> m.getName()).orElse("unknown");
        // ===== LAB 3 | HOMEWORK / LOG BOOK TITLE: resolve human-readable book title, falling back to unknown. =====
        String book = bookId == null ? "unknown" : books.findById(bookId).map(b -> b.getTitle()).orElse("unknown");
        // ===== LAB 3 | HOMEWORK / EXECUTION TIME: start monotonic timer just before intercepted method. =====
        long start = System.nanoTime();
        try {
            // ===== LAB 3 | HOMEWORK / CONTINUE ORIGINAL OPERATION: invoke the service through the AOP chain. =====
            return call.proceed();
        // ===== LAB 3 | HOMEWORK / ALWAYS LOG: finally runs on successful borrow/return AND on thrown exception. =====
        } finally {
            // ===== LAB 3 | HOMEWORK / AUDIT LOG: include method, member, book and elapsed milliseconds. =====
            log.info("operation={} member={} book={} durationMs={}", operation, member, book,
                    (System.nanoTime() - start) / 1_000_000.0);
        }
    }
}
