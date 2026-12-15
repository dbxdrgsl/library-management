package com.example.model;

import java.time.LocalDateTime;
import java.util.Objects;

// ===== LAB 3 | HOMEWORK / DOMAIN MODEL 3: an individual loan links memberId and bookId with borrow/return times. =====
public class Borrowing {
    private final Long id;
    private final Long memberId;
    private final Long bookId;
    private final LocalDateTime borrowedAt;
    // ===== LAB 3 | HOMEWORK / ACTIVE LOAN: null returnedAt means this loan has not been returned. =====
    private LocalDateTime returnedAt;

    public Borrowing(Long id, Long memberId, Long bookId, LocalDateTime borrowedAt) {
        this.id = Objects.requireNonNull(id);
        this.memberId = Objects.requireNonNull(memberId);
        this.bookId = Objects.requireNonNull(bookId);
        this.borrowedAt = Objects.requireNonNull(borrowedAt);
    }

    public Long getId() { return id; }
    public Long getMemberId() { return memberId; }
    public Long getBookId() { return bookId; }
    public LocalDateTime getBorrowedAt() { return borrowedAt; }
    public LocalDateTime getReturnedAt() { return returnedAt; }
    // ===== LAB 3 | HOMEWORK / ACTIVE-LOAN CHECK: repositories use this to count outstanding loans. =====
    public boolean isActive() { return returnedAt == null; }

    // ===== LAB 3 | HOMEWORK / RETURN STATE: record return time, preventing a second return of the same loan. =====
    public void markReturned() {
        if (!isActive()) throw new IllegalStateException("Borrowing already returned");
        this.returnedAt = LocalDateTime.now();
    }
}
