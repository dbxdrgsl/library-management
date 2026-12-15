package com.example.demo.di;

import org.springframework.stereotype.Component;

// ===== LAB 3 | COMPULSORY: Register a reusable dependency as a Spring bean so Spring can inject it. =====
@Component
public class DemoDependency {
    public String message() {
        return "injected Spring bean";
    }
}
