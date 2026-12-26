package com.uni.helpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Escalation rules of REQ-16. Istanbul is three hours ahead of UTC.
 */
class TicketEscalationTest {

    // Monday 2026-12-21 at 10:00 in Istanbul.
    private static final Instant START = Instant.parse("2026-12-21T07:00:00Z");

    private final WorkingHoursCalendar calendar = new WorkingHoursCalendar();
    private final SlaPolicy policy = new SlaPolicy(calendar);

    private Ticket ticketWith(TicketPriority priority) {
        Ticket ticket = Ticket.create("Projector", "No picture", "owner", START);
        ticket.classify(TicketCategory.HARDWARE, priority, START, policy);
        ticket.assignTo("tech", "tech", START);
        ticket.startWork("tech", START);
        return ticket;
    }

    @ParameterizedTest
    @EnumSource(names = {"HIGH", "CRITICAL"})
    void urgentTicketIsEscalatedAtItsDeadline(TicketPriority priority) {
        Ticket ticket = ticketWith(priority);
        Instant deadline = ticket.getResolutionDeadline();

        ticket.escalateIfOverdue(deadline.minusSeconds(1), policy);
        assertThat(ticket.getEscalatedAt()).isNull();

        ticket.escalateIfOverdue(deadline, policy);
        assertThat(ticket.getEscalatedAt()).isEqualTo(deadline);
    }

    @ParameterizedTest
    @EnumSource(names = {"MEDIUM", "LOW"})
    void otherPrioritiesAreNotEscalated(TicketPriority priority) {
        Ticket ticket = ticketWith(priority);

        ticket.escalateIfOverdue(ticket.getResolutionDeadline().plusSeconds(60), policy);

        assertThat(ticket.getEscalatedAt()).isNull();
    }

    @Test
    void resolvedTicketIsNotEscalated() {
        Ticket ticket = ticketWith(TicketPriority.HIGH);
        Instant late = ticket.getResolutionDeadline().plusSeconds(60);
        ticket.resolve("Replaced the projector lamp", "tech", late);

        ticket.escalateIfOverdue(late.plusSeconds(60), policy);

        assertThat(ticket.getEscalatedAt()).isNull();
    }

    @Test
    void reopenedTicketCanBeEscalatedAgain() {
        Ticket ticket = ticketWith(TicketPriority.CRITICAL);
        Instant late = ticket.getResolutionDeadline().plusSeconds(60);
        ticket.escalateIfOverdue(late, policy);
        ticket.resolve("Restarted the network switch", "tech", late.plusSeconds(60));

        ticket.reopen("owner", late.plusSeconds(120), calendar, policy);
        assertThat(ticket.getEscalatedAt()).isNull();

        Instant newDeadline = ticket.getResolutionDeadline();
        ticket.escalateIfOverdue(newDeadline, policy);
        assertThat(ticket.getEscalatedAt()).isEqualTo(newDeadline);
    }

    @Test
    void escalationTimeIsSavedOnlyOnce() {
        Ticket ticket = ticketWith(TicketPriority.CRITICAL);
        Instant first = ticket.getResolutionDeadline().plusSeconds(60);

        ticket.escalateIfOverdue(first, policy);
        ticket.escalateIfOverdue(first.plusSeconds(3600), policy);

        assertThat(ticket.getEscalatedAt()).isEqualTo(first);
    }

    @Test
    void ticketOnHoldIsNotEscalatedWhileItsTimeIsStopped() {
        Ticket ticket = ticketWith(TicketPriority.CRITICAL);
        Instant oldDeadline = ticket.getResolutionDeadline();
        ticket.hold("Waiting for a part", "tech", START.plusSeconds(3600), policy);

        ticket.escalateIfOverdue(oldDeadline.plusSeconds(3600), policy);

        assertThat(ticket.getEscalatedAt()).isNull();
    }

    @Test
    void ticketThatWasOverdueBeforeTheHoldIsEscalated() {
        Ticket ticket = ticketWith(TicketPriority.CRITICAL);
        Instant late = ticket.getResolutionDeadline().plusSeconds(10);
        ticket.hold("Waiting for a part", "tech", late, policy);

        ticket.escalateIfOverdue(late.plusSeconds(60), policy);

        assertThat(ticket.getEscalatedAt()).isEqualTo(late.plusSeconds(60));
    }

    @Test
    void loweredPriorityKeepsTheEscalation() {
        Ticket ticket = ticketWith(TicketPriority.HIGH);
        Instant late = ticket.getResolutionDeadline().plusSeconds(60);
        ticket.escalateIfOverdue(late, policy);

        ticket.classify(TicketCategory.HARDWARE, TicketPriority.LOW, late.plusSeconds(60), policy);

        assertThat(ticket.getEscalatedAt()).isEqualTo(late);
    }

    @Test
    void overdueTicketIsEscalatedAfterItsPriorityIsRaised() {
        Ticket ticket = ticketWith(TicketPriority.MEDIUM);
        Instant late = ticket.getResolutionDeadline().plusSeconds(60);
        ticket.classify(TicketCategory.HARDWARE, TicketPriority.HIGH, late, policy);

        ticket.escalateIfOverdue(late.plusSeconds(60), policy);

        assertThat(ticket.getEscalatedAt()).isEqualTo(late.plusSeconds(60));
    }
}
