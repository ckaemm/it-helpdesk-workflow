package com.uni.helpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Unit tests for REQ-03 deadlines and breach, REQ-09 counted time and REQ-12 at risk state.
 * 2026-12-21 is a Monday. Times are local times in Istanbul.
 */
class SlaPolicyTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");

    private final SlaPolicy policy = new SlaPolicy(new WorkingHoursCalendar());

    private Ticket ticket;

    @BeforeEach
    void createTicket() {
        ticket = Ticket.create("Projector fault", "No picture in B-104.", "staff-12", at("2026-12-18T09:00"));
    }

    @ParameterizedTest(name = "{0} classified at {1} is due at {2}")
    @CsvSource({
        "HIGH,     2026-12-18T16:30, 2026-12-21T16:30",
        "HIGH,     2026-12-21T13:00, 2026-12-22T12:30",
        "MEDIUM,   2026-12-21T08:30, 2026-12-22T17:30",
        "LOW,      2026-12-21T08:30, 2026-12-25T17:30",
        "CRITICAL, 2026-12-18T22:00, 2026-12-19T02:00"
    })
    void setsDeadlineWhenTicketIsClassified(TicketPriority priority, String classifiedAt, String expected) {
        classify(priority, classifiedAt);

        assertThat(ticket.getResolutionDeadline()).isEqualTo(at(expected));
    }

    @Test
    void raisedPriorityCountsFromTheChange() {
        classify(TicketPriority.HIGH, "2026-12-21T09:00");

        classify(TicketPriority.CRITICAL, "2026-12-21T13:30");

        assertThat(ticket.getResolutionDeadline()).isEqualTo(at("2026-12-21T17:30"));
    }

    @Test
    void raisedPriorityNeverMovesTheDeadlineLater() {
        classify(TicketPriority.HIGH, "2026-12-21T08:30");

        classify(TicketPriority.CRITICAL, "2026-12-21T16:00");

        assertThat(ticket.getResolutionDeadline()).isEqualTo(at("2026-12-21T17:30"));
    }

    @Test
    void loweredPriorityCountsFromTheFirstClassification() {
        classify(TicketPriority.HIGH, "2026-12-21T09:00");

        classify(TicketPriority.MEDIUM, "2026-12-21T11:00");

        assertThat(ticket.getResolutionDeadline()).isEqualTo(at("2026-12-23T09:00"));
    }

    @Test
    void loweredPriorityNeverMovesTheDeadlineEarlier() {
        classify(TicketPriority.LOW, "2026-12-21T08:30");
        assertThat(ticket.getResolutionDeadline()).isEqualTo(at("2026-12-25T17:30"));

        classify(TicketPriority.HIGH, "2026-12-23T10:00");
        assertThat(ticket.getResolutionDeadline()).isEqualTo(at("2026-12-24T10:00"));

        classify(TicketPriority.MEDIUM, "2026-12-23T11:00");
        assertThat(ticket.getResolutionDeadline()).isEqualTo(at("2026-12-24T10:00"));
        assertThat(policy.stateOf(ticket, at("2026-12-23T11:00"))).isEqualTo(SlaState.ON_TRACK);
    }

    @Test
    void passedDeadlineDoesNotMove() {
        classify(TicketPriority.CRITICAL, "2026-12-21T09:00");

        classify(TicketPriority.LOW, "2026-12-21T13:00");

        assertThat(ticket.getResolutionDeadline()).isEqualTo(at("2026-12-21T13:00"));
        assertThat(policy.stateOf(ticket, at("2026-12-21T13:00"))).isEqualTo(SlaState.BREACHED);
    }

    @Test
    void changingOnlyTheCategoryDoesNotMoveTheDeadline() {
        classify(TicketPriority.HIGH, "2026-12-21T09:00");

        ticket.classify(TicketCategory.NETWORK, TicketPriority.HIGH, at("2026-12-21T11:00"), policy);

        assertThat(ticket.getResolutionDeadline()).isEqualTo(at("2026-12-22T09:00"));
    }

    @Test
    void ticketWithoutPriorityHasNoDeadlineAndNoState() {
        assertThat(ticket.getResolutionDeadline()).isNull();
        assertThat(policy.stateOf(ticket, at("2026-12-30T09:00"))).isNull();
    }

    @ParameterizedTest(name = "HIGH, due on Tuesday at 08:45, is {1} at {0}")
    @CsvSource({
        "2026-12-21T17:14,    ON_TRACK",
        "2026-12-21T17:15,    AT_RISK",
        "2026-12-21T20:00,    AT_RISK",
        "2026-12-22T08:44:59, AT_RISK",
        "2026-12-22T08:45,    BREACHED",
        "2026-12-23T10:00,    BREACHED"
    })
    void countsTheLast30MinutesInWorkingTime(String now, SlaState expected) {
        classify(TicketPriority.HIGH, "2026-12-21T08:45");

        assertThat(policy.stateOf(ticket, at(now))).isEqualTo(expected);
    }

    @ParameterizedTest(name = "CRITICAL, due at 13:15, is {1} at {0}")
    @CsvSource({
        "2026-12-21T12:44, ON_TRACK",
        "2026-12-21T12:45, AT_RISK",
        "2026-12-21T13:15, BREACHED"
    })
    void countsTheLast30MinutesOfCriticalInNormalTime(String now, SlaState expected) {
        classify(TicketPriority.CRITICAL, "2026-12-21T09:15");

        assertThat(policy.stateOf(ticket, at(now))).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}: resolved at {1} is {2}")
    @CsvSource({
        "RESOLVED, 2026-12-22T08:44:59, ON_TRACK",
        "CLOSED,   2026-12-22T08:44:59, ON_TRACK",
        "RESOLVED, 2026-12-22T08:45,    BREACHED"
    })
    void usesTheResolutionTimeOfFinishedTickets(TicketStatus status, String resolvedAt, SlaState expected) {
        classify(TicketPriority.HIGH, "2026-12-21T08:45");
        // The transition to RESOLVED is implemented later in #8.
        ReflectionTestUtils.setField(ticket, "status", status);
        ReflectionTestUtils.setField(ticket, "resolvedAt", at(resolvedAt));

        assertThat(policy.stateOf(ticket, at("2026-12-24T10:00"))).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}: 12:00 to 14:00 counts as {1}")
    @CsvSource({"LOW, PT1H", "MEDIUM, PT1H", "HIGH, PT1H", "CRITICAL, PT2H"})
    void countsAllTimeOnlyForCritical(TicketPriority priority, Duration expected) {
        assertThat(policy.countedTime(priority, at("2026-12-21T12:00"), at("2026-12-21T14:00")))
                .isEqualTo(expected);
    }

    private void classify(TicketPriority priority, String now) {
        ticket.classify(TicketCategory.HARDWARE, priority, at(now), policy);
    }

    private static Instant at(String istanbulTime) {
        return LocalDateTime.parse(istanbulTime).atZone(ISTANBUL).toInstant();
    }
}
