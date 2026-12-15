package com.example.demo.repository;

import com.example.model.Member;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// ===== LAB 3 | HOMEWORK / IN-MEMORY MEMBERS: @Repository registers the repository as a Spring bean. =====
@Repository
public class MemberRepository {
    // ===== LAB 3 | HOMEWORK / MAP STORAGE: keyed by member ID; no JPA or database is required. =====
    private final Map<Long, Member> members = new ConcurrentHashMap<>();

    // ===== LAB 3 | HOMEWORK / SAVE MEMBER: put new or updated members into the Map. =====
    public Member save(Member member) {
        members.put(member.getId(), member);
        return member;
    }

    // ===== LAB 3 | HOMEWORK / FIND MEMBER: look up an ID; Optional handles missing members. =====
    public Optional<Member> findById(Long id) {
        return Optional.ofNullable(members.get(id));
    }

    // ===== LAB 3 | HOMEWORK / LIST MEMBERS: return members as a stable ID-sorted list. =====
    public List<Member> findAll() {
        return members.values().stream().sorted(Comparator.comparing(Member::getId)).toList();
    }
}
