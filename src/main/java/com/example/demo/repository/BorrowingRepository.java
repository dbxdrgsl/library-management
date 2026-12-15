package com.example.demo.repository;

import com.example.model.Borrowing;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

// ===== LAB 3 | HOMEWORK / IN-MEMORY BORROWINGS: track each loan without a database. =====
@Repository
public class BorrowingRepository {
    // ===== LAB 3 | HOMEWORK / MAP STORAGE: loans are indexed by borrowing ID. =====
    private final Map<Long, Borrowing> borrowings = new ConcurrentHashMap<>();
    // ===== LAB 3 | HOMEWORK / BORROWING IDS: generate unique loan IDs when a new loan is created. =====
    private final AtomicLong nextId = new AtomicLong(1);

    public Long nextId() { return nextId.getAndIncrement(); }

    // ===== LAB 3 | HOMEWORK / SAVE BORROWING: retain the loan, including its later return timestamp. =====
    public Borrowing save(Borrowing borrowing) {
        borrowings.put(borrowing.getId(), borrowing);
        return borrowing;
    }

    // ===== LAB 3 | HOMEWORK / LOOKUP LOAN: needed for returns and auditing. =====
    public Optional<Borrowing> findById(Long id) {
        return Optional.ofNullable(borrowings.get(id));
    }

    // ===== LAB 3 | HOMEWORK / LIST LOANS: include active and already-returned borrowings. =====
    public List<Borrowing> findAll() {
        return borrowings.values().stream().sorted(Comparator.comparing(Borrowing::getId)).toList();
    }

    // ===== LAB 3 | HOMEWORK / ACTIVE-BY-MEMBER: find exactly the loans a member has not returned. =====
    public List<Borrowing> findActiveByMemberId(Long memberId) {
        return borrowings.values().stream()
                .filter(b -> b.getMemberId().equals(memberId) && b.isActive())
                .sorted(Comparator.comparing(Borrowing::getId)).toList();
    }

    // ===== LAB 3 | HOMEWORK / COUNT ACTIVE: used by BorrowingPolicy to enforce the borrowing limit. =====
    public long countActiveByMemberId(Long memberId) {
        return findActiveByMemberId(memberId).size();
    }

    // ===== LAB 3 | HOMEWORK / ACTIVE-BY-BOOK: prevent lending a copy already on loan. =====
    public Optional<Borrowing> findActiveByBookId(Long bookId) {
        return borrowings.values().stream()
                .filter(b -> b.getBookId().equals(bookId) && b.isActive()).findFirst();
    }
}
