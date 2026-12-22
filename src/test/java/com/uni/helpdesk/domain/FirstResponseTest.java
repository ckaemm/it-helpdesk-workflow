package com.uni.helpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * First response rules of REQ-08 and decision table DT-2. Istanbul is three hours ahead of UTC.
 */
class FirstResponseTest {

    // Monday 2026-12-21 at 10:00 in Istanbul.
    private static final Instant CREATED = Instant.parse("2026-12-21T07:00:00Z");

    private final SlaPolicy policy = new SlaPolicy(new WorkingHoursCalendar());

    private static Ticket createdAt(Instant time) {
        return Ticket.create("Lamp fault", "No picture", "owner", time);
    }

    private void classify(Ticket ticket, TicketPriority priority, Instant now) {
        ticket.classify(TicketCategory.HARDWARE, priority, now, policy);
    }

    @ParameterizedTest
    @CsvSource({
            // Monday 10:00. The four hours skip the lunch break.
            "CRITICAL, 2026-12-21T07:00:00Z, 2026-12-21T07:15:00Z",
            "HIGH,     2026-12-21T07:00:00Z, 2026-12-21T08:00:00Z",
            "MEDIUM,   2026-12-21T07:00:00Z, 2026-12-21T12:00:00Z",
            "LOW,      2026-12-21T07:00:00Z, 2026-12-21T12:00:00Z",
            // Monday 22:00. HIGH starts on Tuesday at 08:30, CRITICAL counts all hours.
            "HIGH,     2026-12-21T19:00:00Z, 2026-12-22T06:30:00Z",
            "CRITICAL, 2026-12-21T19:00:00Z, 2026-12-21T19:15:00Z"
    })
    void deadlineCountsFromTheCreation(TicketPriority priority, Instant created, Instant deadline) {
        Ticket ticket = createdAt(created);

        classify(ticket, priority, created.plusSeconds(300));

        assertThat(ticket.getFirstResponseDeadline()).isEqualTo(deadline);
    }

    @Test
    void ticketWithoutPriorityHasNoDeadline() {
        assertThat(createdAt(CREATED).getFirstResponseDeadline()).isNull();
    }

    @Test
    void newPriorityBeforeTheFirstAssignmentChangesTheDeadline() {
        Ticket ticket = createdAt(CREATED);
        classify(ticket, TicketPriority.HIGH, CREATED.plusSeconds(300));

        classify(ticket, TicketPriority.CRITICAL, CREATED.plusSeconds(1200));
        assertThat(ticket.getFirstResponseDeadline()).isEqualTo(CREATED.plusSeconds(900));

        classify(ticket, TicketPriority.HIGH, CREATED.plusSeconds(1500));
        assertThat(ticket.getFirstResponseDeadline()).isEqualTo(CREATED.plusSeconds(3600));
    }
}
