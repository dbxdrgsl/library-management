package com.example.demo.config;

import com.example.demo.repository.BookRepository;
import com.example.demo.repository.MemberRepository;
import com.example.model.Book;
import com.example.model.Member;
import com.example.model.MemberRole;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// ===== LAB 3 | HOMEWORK / SAMPLE DATA: define a Spring configuration for reproducible demonstration data. =====
@Configuration
public class SampleData {
    // ===== LAB 3 | HOMEWORK / STARTUP INITIALIZATION: CommandLineRunner runs after Spring initializes its beans. =====
    @Bean
    CommandLineRunner seedLibrary(MemberRepository members, BookRepository books) {
        return args -> {
            // ===== LAB 3 | HOMEWORK / SEED MEMBERS: create one sample member in each role (STUDENT, REGULAR, PREMIUM). =====
            members.save(new Member(1L, "Alice", MemberRole.STUDENT));
            members.save(new Member(2L, "Bob", MemberRole.REGULAR));
            members.save(new Member(3L, "Carol", MemberRole.PREMIUM));

            // ===== LAB 3 | HOMEWORK / SEED BOOKS: initialize several in-memory books for manual borrow/return tests. =====
            books.save(new Book(1L, "Clean Code", "Robert C. Martin"));
            books.save(new Book(2L, "Effective Java", "Joshua Bloch"));
            books.save(new Book(3L, "Design Patterns", "Gamma et al."));
            books.save(new Book(4L, "Refactoring", "Martin Fowler"));
            books.save(new Book(5L, "Java Concurrency in Practice", "Brian Goetz"));
            books.save(new Book(6L, "The Pragmatic Programmer", "Hunt and Thomas"));
        };
    }
}
