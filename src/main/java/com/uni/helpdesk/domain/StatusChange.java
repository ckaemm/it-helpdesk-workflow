package com.uni.helpdesk.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.Instant;

@Embeddable
public record StatusChange(
        @Enumerated(EnumType.STRING) TicketStatus oldStatus,
        @Enumerated(EnumType.STRING) TicketStatus newStatus,
        @Column(columnDefinition = "text") String changedBy,
        Instant changedAt,
        @Column(columnDefinition = "text") String reason) {
}
