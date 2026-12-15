package com.example.demo.event;

// ===== LAB 3 | HOMEWORK / EVENT PAYLOAD: identifies member and active-loan count at event time. =====
public record BorrowingThresholdEvent(Long memberId, String memberName, long activeBooks) {}
