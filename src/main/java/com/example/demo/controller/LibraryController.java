package com.example.demo.controller;

import com.example.demo.policy.BorrowingPolicy;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.BorrowingRepository;
import com.example.demo.repository.MemberRepository;
import com.example.demo.service.BorrowingService;
import com.example.model.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

// ===== LAB 3 | HOMEWORK / DEMO API: expose the library operations over HTTP for manual testing. =====
@RestController
// ===== LAB 3 | HOMEWORK / URL PREFIX: all library endpoints are grouped under /api. =====
@RequestMapping("/api")
public class LibraryController {
    private final MemberRepository members;
    private final BookRepository books;
    private final BorrowingRepository borrowings;
    private final BorrowingService service;
    private final BorrowingPolicy policy;

    // ===== LAB 3 | HOMEWORK / CONSTRUCTOR DI: controller receives repositories, service and selected policy. =====
    public LibraryController(MemberRepository members, BookRepository books,
                             BorrowingRepository borrowings, BorrowingService service,
                             BorrowingPolicy policy) {
        this.members = members;
        this.books = books;
        this.borrowings = borrowings;
        this.service = service;
        this.policy = policy;
    }

    // ===== LAB 3 | HOMEWORK / DEMO MEMBERS: inspect members populated in the in-memory repository. =====
    @GetMapping("/members")
    public List<Member> members() { return members.findAll(); }

    // ===== LAB 3 | HOMEWORK / DEMO BOOKS: inspect all books, including their available flag. =====
    @GetMapping("/books")
    public List<Book> books() { return books.findAll(); }

    // ===== LAB 3 | HOMEWORK / DEMO LOANS: list recorded loan objects. =====
    @GetMapping("/borrowings")
    public List<Borrowing> borrowings() { return borrowings.findAll(); }

    // ===== LAB 3 | HOMEWORK / ACTIVE LOANS: demonstrate findActiveByMemberId through an HTTP endpoint. =====
    @GetMapping("/borrowings/active/member/{memberId}")
    public List<Borrowing> activeBorrowings(@PathVariable Long memberId) {
        return borrowings.findActiveByMemberId(memberId);
    }

    // ===== LAB 3 | HOMEWORK / POLICY SELECTION PROOF: show which BorrowingPolicy Spring injected and the resulting member limits. =====
    @GetMapping("/policy")
    public Map<String, Object> policy() {
        return Map.of(
                "implementation", policy.getClass().getSimpleName(),
                "memberLimits", members.findAll().stream().collect(
                        java.util.stream.Collectors.toMap(
                                m -> m.getName(), policy::maximumBooks)));
    }

    // ===== LAB 3 | HOMEWORK / BORROW DEMO: calling the injected service triggers validation, audit and error aspects. =====
    @PostMapping("/borrow")
    public Borrowing borrow(@RequestParam Long memberId, @RequestParam Long bookId) {
        return service.borrow(memberId, bookId);
    }

    // ===== LAB 3 | HOMEWORK / RETURN DEMO: calling the service triggers the audit aspect and frees the book. =====
    @PostMapping("/return/{borrowingId}")
    public Borrowing returnBook(@PathVariable Long borrowingId) {
        return service.returnBook(borrowingId);
    }
}
