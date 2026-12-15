package com.example.demo.service;

import com.example.demo.event.BorrowingThresholdEvent;
import com.example.demo.exception.BorrowingException;
import com.example.demo.policy.BorrowingPolicy;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.BorrowingRepository;
import com.example.demo.repository.MemberRepository;
import com.example.model.Book;
import com.example.model.Borrowing;
import com.example.model.Member;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

// ===== LAB 3 | HOMEWORK / BORROWING SERVICE: Spring manages the use-case implementation as a service bean. =====
@Service
public class BorrowingService {
    private final MemberRepository members;
    private final BookRepository books;
    private final BorrowingRepository borrowings;
    // ===== LAB 3 | HOMEWORK / EVENT DEPENDENCY: publish a Spring event when the member crosses the threshold. =====
    private final ApplicationEventPublisher events;
    // ===== LAB 3 | HOMEWORK / POLICY INJECTION: depends on the interface; Spring supplies fixed OR role policy. =====
    private final BorrowingPolicy policy;
    // ===== LAB 3 | HOMEWORK / THRESHOLD: configurable number of active loans above which an event is sent. =====
    private final int eventThreshold;

    // ===== LAB 3 | HOMEWORK / CONSTRUCTOR INJECTION: ALL repositories, publisher and policy are provided by Spring. =====
    public BorrowingService(MemberRepository members,
                            BookRepository books,
                            BorrowingRepository borrowings,
                            ApplicationEventPublisher events,
                            BorrowingPolicy policy,
                            @Value("${library.event-threshold:1}") int eventThreshold) {
        this.members = members;
        this.books = books;
        this.borrowings = borrowings;
        this.events = events;
        this.policy = policy;
        // ===== LAB 3 | HOMEWORK / CUSTOM PROPERTY: @Value binds library.event-threshold (default 1) to this field. =====
        this.eventThreshold = eventThreshold;
    }

    // AOP validation is applied before this method is entered.
    // ===== LAB 3 | HOMEWORK / BORROW OPERATION: validates, records the loan and publishes an event if needed. =====
    public Borrowing borrow(Long memberId, Long bookId) {
        // ===== LAB 3 | HOMEWORK / MEMBER VALIDATION: service also checks member existence for defense in depth. =====
        Member member = members.findById(memberId)
                .orElseThrow(() -> new BorrowingException("Member not found: " + memberId));
        // ===== LAB 3 | HOMEWORK / BOOK VALIDATION: reject a missing book with our custom exception. =====
        Book book = books.findById(bookId)
                .orElseThrow(() -> new BorrowingException("Book not found: " + bookId));

        // Service-level checks also protect the invariant independently of the AOP advice.
        // ===== LAB 3 | HOMEWORK / INJECTED POLICY: service actually consults the selected policy before lending. =====
        if (!policy.canBorrow(member, borrowings.countActiveByMemberId(memberId))) {
            throw new BorrowingException("Borrowing limit reached for " + member.getName());
        }
        // ===== LAB 3 | HOMEWORK / AVAILABILITY: a physical copy cannot be borrowed twice at the same time. =====
        if (!book.isAvailable() || borrowings.findActiveByBookId(bookId).isPresent()) {
            throw new BorrowingException("Book is unavailable: " + book.getTitle());
        }

        // ===== LAB 3 | HOMEWORK / CREATE LOAN: link member and book, assign ID and timestamp. =====
        Borrowing borrowing = new Borrowing(borrowings.nextId(), memberId, bookId, LocalDateTime.now());
        // ===== LAB 3 | HOMEWORK / MARK AS BORROWED: immediately flag the selected book as unavailable. =====
        book.setAvailable(false);
        // ===== LAB 3 | HOMEWORK / PERSIST IN MEMORY: add the borrowing to BorrowingRepository. =====
        borrowings.save(borrowing);

        // ===== LAB 3 | HOMEWORK / POST-BORROW COUNT: calculate active loans AFTER recording the new borrowing. =====
        long activeCount = borrowings.countActiveByMemberId(memberId);
        // ===== LAB 3 | HOMEWORK / EVENT CONDITION: publish when active books EXCEED (not equal) the configured threshold. =====
        if (activeCount > eventThreshold) {
            // ===== LAB 3 | HOMEWORK / PUBLISH EVENT: listener is invoked by Spring's application event mechanism. =====
            events.publishEvent(new BorrowingThresholdEvent(memberId, member.getName(), activeCount));
        }
        return borrowing;
    }

    // ===== LAB 3 | HOMEWORK / RETURN OPERATION: look up active loan, record return and free the book. =====
    public Borrowing returnBook(Long borrowingId) {
        Borrowing borrowing = borrowings.findById(borrowingId)
                .orElseThrow(() -> new BorrowingException("Borrowing not found: " + borrowingId));
        // ===== LAB 3 | HOMEWORK / REJECT DUPLICATE RETURN: already returned loans cannot be returned again. =====
        if (!borrowing.isActive()) {
            throw new BorrowingException("Borrowing has already been returned: " + borrowingId);
        }

        Book book = books.findById(borrowing.getBookId())
                .orElseThrow(() -> new BorrowingException("Book not found: " + borrowing.getBookId()));
        // ===== LAB 3 | HOMEWORK / RECORD RETURN: populate returnedAt on the existing loan. =====
        borrowing.markReturned();
        // ===== LAB 3 | HOMEWORK / RESTORE AVAILABILITY: this physical book can now be lent again. =====
        book.setAvailable(true);
        return borrowing;
    }
}
