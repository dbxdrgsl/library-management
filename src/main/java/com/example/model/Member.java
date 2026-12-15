package com.example.model;

import java.util.Objects;

// ===== LAB 3 | HOMEWORK / DOMAIN MODEL 1: a library member has an ID, name and membership role. =====
public class Member {
    private final Long id;
    private final String name;
    // ===== LAB 3 | HOMEWORK / ROLE-DEPENDENT POLICY: members carry the role used to choose a borrowing limit. =====
    private final MemberRole role;

    // ===== LAB 3 | HOMEWORK / DOMAIN MODEL: construct a complete member without persistence dependencies. =====
    public Member(Long id, String name, MemberRole role) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.role = Objects.requireNonNull(role);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public MemberRole getRole() { return role; }
}
