package com.example.demo.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// ===== LAB 3 | HOMEWORK / EVENT LISTENER BEAN: Spring discovers the event handler automatically. =====
@Component
public class BorrowingThresholdListener {
    private static final Logger log = LoggerFactory.getLogger(BorrowingThresholdListener.class);

    // ===== LAB 3 | HOMEWORK / EVENT HANDLER: @EventListener subscribes to BorrowingThresholdEvent. =====
    @EventListener
    public void onThresholdExceeded(BorrowingThresholdEvent event) {
        // ===== LAB 3 | HOMEWORK / EVENT RESPONSE: record who crossed the threshold and their active count. =====
        log.warn("Borrowing threshold exceeded: member={} (id={}), activeBooks={}",
                event.memberName(), event.memberId(), event.activeBooks());
    }
}
