package com.uni.helpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.OffsetDateTime;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HoldPriorityRegressionTest {
    private final SlaPolicy policy = new SlaPolicy(new WorkingHoursCalendar());

    @ParameterizedTest
    @ValueSource(strings = {"2026-12-21T10:00", "2026-12-21T09:00"})
    void loweringToHighDoesNotConvertWeekendHoursIntoWorkingHours(String changeTime) {
        Instant start = istanbul("2026-12-18T16:30");
        Instant resume = istanbul("2026-12-21T09:30");
        Instant change = istanbul(changeTime);
        Ticket ticket = workingTicket(TicketPriority.CRITICAL, start);
        ticket.hold("Parts", "tech", start, policy);
        if (change.isBefore(resume)) {
            classify(ticket, TicketPriority.HIGH, change);
            ticket.resume("tech", resume, policy);
        } else {
            ticket.resume("tech", resume, policy);
            classify(ticket, TicketPriority.HIGH, change);
        }

        // Both downgrade times earn two HIGH working hours across the weekend (CH-011).
        assertThat(ticket.getResolutionDeadline()).isEqualTo(istanbul("2026-12-22T09:30"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-12-22T08:00", "2026-12-22T09:30"})
    void resumingAfterAnOvernightHoldDoesNotCauseABreach(String resumeTime) {
        Ticket ticket = workingTicket(TicketPriority.LOW, istanbul("2026-12-21T08:30"));
        classify(ticket, TicketPriority.CRITICAL, istanbul("2026-12-21T17:00"));
        Instant hold = istanbul("2026-12-21T18:00");
        classify(ticket, TicketPriority.HIGH, hold);
        assertThat(ticket.getResolutionDeadline()).isEqualTo(istanbul("2026-12-21T21:00"));
        assertThat(policy.stateOf(ticket, hold)).isEqualTo(SlaState.AT_RISK);

        ticket.hold("Parts", "tech", hold, policy);
        Instant resume = istanbul(resumeTime);
        assertThat(policy.stateOf(ticket, resume)).isEqualTo(SlaState.AT_RISK);
        ticket.resume("tech", resume, policy);
        assertThat(policy.stateOf(ticket, resume)).isNotEqualTo(SlaState.BREACHED);
    }

    private Ticket workingTicket(TicketPriority priority, Instant start) {
        Ticket ticket = Ticket.create("Lamp fault", "No picture", "owner", start);
        ticket.assignTo("tech", "boss", start);
        classify(ticket, priority, start);
        ticket.startWork("tech", start);
        return ticket;
    }

    private void classify(Ticket ticket, TicketPriority priority, Instant at) {
        ticket.classify(TicketCategory.HARDWARE, priority, at, policy);
    }

    private static Instant istanbul(String localTime) {
        return OffsetDateTime.parse(localTime + ":00+03:00").toInstant();
    }
}
