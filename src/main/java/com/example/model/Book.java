package com.example.model;

import java.util.Objects;

// ===== LAB 3 | HOMEWORK / DOMAIN MODEL 2: a book has an ID, title, author and availability state. =====
public class Book {
    private final Long id;
    private final String title;
    private final String author;
    // ===== LAB 3 | HOMEWORK / AVAILABILITY: a newly-created book starts available for borrowing. =====
    private boolean available = true;

    public Book(Long id, String title, String author) {
        this.id = Objects.requireNonNull(id);
        this.title = Objects.requireNonNull(title);
        this.author = Objects.requireNonNull(author);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isAvailable() { return available; }
    // ===== LAB 3 | HOMEWORK / AVAILABILITY UPDATE: service marks books unavailable when borrowed and available when returned. =====
    public void setAvailable(boolean available) { this.available = available; }
}
