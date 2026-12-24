package com.uni.helpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.util.ReflectionTestUtils;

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

    @ParameterizedTest
    @CsvSource({"3600, false", "3601, true"})
    void firstAssignmentIsLateOnlyAfterTheDeadline(long seconds, boolean late) {
        Ticket ticket = createdAt(CREATED);
        classify(ticket, TicketPriority.HIGH, CREATED.plusSeconds(300));
        Instant assigned = CREATED.plusSeconds(seconds);

        ticket.assignTo("tech", "tech", assigned);

        assertThat(ticket.getFirstResponseAt()).isEqualTo(assigned);
        assertThat(ticket.isFirstResponseLate(assigned.plusSeconds(86_400))).isEqualTo(late);
    }

    @Test
    void reassignmentAndNewPriorityDoNotChangeTheResult() {
        Ticket ticket = createdAt(CREATED);
        classify(ticket, TicketPriority.HIGH, CREATED.plusSeconds(300));
        Instant assigned = CREATED.plusSeconds(1200);
        ticket.assignTo("tech", "tech", assigned);

        ticket.assignTo("other", "boss", CREATED.plusSeconds(7200));
        classify(ticket, TicketPriority.CRITICAL, CREATED.plusSeconds(7200));

        assertThat(ticket.getFirstResponseAt()).isEqualTo(assigned);
        assertThat(ticket.getFirstResponseDeadline()).isEqualTo(CREATED.plusSeconds(3600));
        assertThat(ticket.isFirstResponseLate(CREATED.plusSeconds(7200))).isFalse();
    }

    @Test
    void assignmentBeforeTheClassificationIsComparedWithTheFirstPriority() {
        Ticket ticket = createdAt(CREATED);
        Instant assigned = CREATED.plusSeconds(1200);
        ticket.assignTo("tech", "tech", assigned);
        assertThat(ticket.isFirstResponseLate(assigned)).isNull();

        classify(ticket, TicketPriority.CRITICAL, CREATED.plusSeconds(1800));
        assertThat(ticket.isFirstResponseLate(CREATED.plusSeconds(1800))).isTrue();

        classify(ticket, TicketPriority.LOW, CREATED.plusSeconds(1900));
        assertThat(ticket.isFirstResponseLate(CREATED.plusSeconds(1900))).isTrue();
    }

    @Test
    void waitingTicketIsLateAfterTheDeadline() {
        Ticket ticket = createdAt(CREATED);
        classify(ticket, TicketPriority.HIGH, CREATED.plusSeconds(300));

        assertThat(ticket.isFirstResponseLate(CREATED.plusSeconds(3600))).isFalse();
        assertThat(ticket.isFirstResponseLate(CREATED.plusSeconds(3601))).isTrue();
    }

    @Test
    void oldAssignedTicketWithoutRecordedResponseHasNoResult() {
        Ticket ticket = createdAt(CREATED);
        ReflectionTestUtils.setField(ticket, "status", TicketStatus.ASSIGNED);
        ReflectionTestUtils.setField(ticket, "assigneeId", "tech");

        classify(ticket, TicketPriority.HIGH, CREATED.plusSeconds(300));
        ticket.assignTo("other", "boss", CREATED.plusSeconds(7200));

        assertThat(ticket.getFirstResponseAt()).isNull();
        assertThat(ticket.isFirstResponseLate(CREATED.plusSeconds(7200))).isNull();
    }
}
