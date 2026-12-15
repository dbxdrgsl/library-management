package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// ===== LAB 3 | COMPULSORY: Spring Boot entry point; component scanning discovers our DI demo, repositories, services, policies and AOP aspects. =====
@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
