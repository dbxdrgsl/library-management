package com.example.demo.repository;

import com.example.model.Book;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// ===== LAB 3 | HOMEWORK / IN-MEMORY BOOKS: Spring-managed repository, not a JPA repository. =====
@Repository
public class BookRepository {
    // ===== LAB 3 | HOMEWORK / MAP STORAGE: each book is stored under its numeric ID. =====
    private final Map<Long, Book> books = new ConcurrentHashMap<>();

    // ===== LAB 3 | HOMEWORK / SAVE BOOK: store or replace a Book in the Map. =====
    public Book save(Book book) {
        books.put(book.getId(), book);
        return book;
    }

    // ===== LAB 3 | HOMEWORK / BOOK LOOKUP: Optional.empty means no book with that ID exists. =====
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(books.get(id));
    }

    // ===== LAB 3 | HOMEWORK / LIST BOOKS: exposes all available and borrowed books. =====
    public List<Book> findAll() {
        return books.values().stream().sorted(Comparator.comparing(Book::getId)).toList();
    }
}
