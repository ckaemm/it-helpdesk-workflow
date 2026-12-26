package com.uni.helpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.uni.helpdesk.domain.DashboardSummary.UrgentTicket;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Unit tests for REQ-07 dashboard numbers and the order of urgent tickets.
 * 2026-12-21 is a Monday. Times are local times in Istanbul.
 */
class DashboardSummaryTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final Instant NOW = at("2026-12-21T12:00");

    private final SlaPolicy policy = new SlaPolicy(new WorkingHoursCalendar());
    private final List<Ticket> tickets = new ArrayList<>();

    @Test
    void showsZerosWhenThereAreNoTickets() {
        DashboardSummary summary = summary();

        assertThat(summary.byStatus()).containsOnlyKeys(
                "NEW", "ASSIGNED", "IN_PROGRESS", "ON_HOLD", "RESOLVED", "REOPENED", "CLOSED");
        assertThat(summary.byStatus().values()).containsOnly(0);
        assertThat(summary.byPriority())
                .isEqualTo(Map.of("LOW", 0, "MEDIUM", 0, "HIGH", 0, "CRITICAL", 0, "UNCLASSIFIED", 0));
        assertThat(summary.bySlaState()).isEqualTo(slaStates(0, 0, 0));
        assertThat(summary.onHoldBySlaState()).isEqualTo(slaStates(0, 0, 0));
        assertThat(summary.urgentTickets()).isEmpty();
        assertThat(summary.byTechnician()).isEmpty();
        assertThat(summary.unassigned()).isZero();
    }

    @Test
    void countsFinishedTicketsOnlyByStatus() {
        newTicket("New");
        working("Working", TicketPriority.HIGH, "2026-12-21T11:00", "tech-a");
        resolved("Resolved", "tech-a");
        resolved("Closed", "tech-a").close("staff-12", false, null, NOW);

        DashboardSummary summary = summary();

        assertThat(summary.byStatus())
                .containsEntry("NEW", 1)
                .containsEntry("IN_PROGRESS", 1)
                .containsEntry("RESOLVED", 1)
                .containsEntry("CLOSED", 1)
                .containsEntry("ASSIGNED", 0);
        assertThat(summary.byPriority())
                .isEqualTo(Map.of("LOW", 0, "MEDIUM", 0, "HIGH", 1, "CRITICAL", 0, "UNCLASSIFIED", 1));
        assertThat(summary.bySlaState()).isEqualTo(slaStates(1, 0, 0));
        assertThat(summary.urgentTickets()).isEmpty();
        assertThat(summary.byTechnician()).isEqualTo(Map.of("tech-a", 1));
        assertThat(summary.unassigned()).isEqualTo(1);
    }

    @Test
    void countsOpenTicketsPerTechnician() {
        working("First", TicketPriority.LOW, "2026-12-21T11:00", "tech-a");
        working("Second", TicketPriority.MEDIUM, "2026-12-21T11:00", "tech-a");
        working("Third", TicketPriority.LOW, "2026-12-21T11:00", "tech-b");
        newTicket("Fourth");

        assertThat(summary().byTechnician()).isEqualTo(Map.of("tech-a", 2, "tech-b", 1));
        assertThat(summary().unassigned()).isEqualTo(1);
    }

    @Test
    void countsSlaStatesAtTheGivenTime() {
        // Due at 12:31, 12:30 and 12:00.
        working("On track", TicketPriority.CRITICAL, "2026-12-21T08:31", "tech-a");
        working("At risk", TicketPriority.CRITICAL, "2026-12-21T08:30", "tech-a");
        working("Breached", TicketPriority.CRITICAL, "2026-12-21T08:00", "tech-a");

        assertThat(summary().bySlaState()).isEqualTo(slaStates(1, 1, 1));
        assertThat(summary().onHoldBySlaState()).isEqualTo(slaStates(0, 0, 0));
    }

    @Test
    void keepsTheFrozenStateOfTicketsOnHoldAndCountsThemSeparately() {
        // Due at 10:00, but on hold since 09:40.
        working("Held", TicketPriority.CRITICAL, "2026-12-21T06:00", "tech-a")
                .hold("Waiting for parts", "tech-a", at("2026-12-21T09:40"), policy);
        working("Active", TicketPriority.CRITICAL, "2026-12-21T08:30", "tech-a");

        assertThat(summary().bySlaState()).isEqualTo(slaStates(0, 2, 0));
        assertThat(summary().onHoldBySlaState()).isEqualTo(slaStates(0, 1, 0));
    }

    @Test
    void sortsUrgentTicketsByGroupAndDeadline() {
        working("Critical due 13:00", TicketPriority.CRITICAL, "2026-12-21T09:00", "tech-a");
        working("Critical held, due 10:00", TicketPriority.CRITICAL, "2026-12-21T06:00", "tech-a")
                .hold("Waiting for parts", "tech-a", at("2026-12-21T09:40"), policy);
        working("High breached Monday 11:00", TicketPriority.HIGH, "2026-12-18T11:00", "tech-a");
        working("High breached Monday 09:00", TicketPriority.HIGH, "2026-12-18T09:00", "tech-a");
        working("Critical breached 11:00", TicketPriority.CRITICAL, "2026-12-21T07:00", "tech-a");
        working("Critical breached 08:00", TicketPriority.CRITICAL, "2026-12-21T04:00", "tech-a");
        working("High on track", TicketPriority.HIGH, "2026-12-21T11:00", "tech-a");

        assertThat(summary().urgentTickets()).extracting(UrgentTicket::title).containsExactly(
                "Critical breached 08:00",
                "Critical breached 11:00",
                "High breached Monday 09:00",
                "High breached Monday 11:00",
                "Critical held, due 10:00",
                "Critical due 13:00");
    }

    @Test
    void showsTheDetailsOfAnUrgentTicket() {
        working("Projector fault", TicketPriority.CRITICAL, "2026-12-21T08:00", "tech-a");

        assertThat(summary().urgentTickets()).containsExactly(new UrgentTicket(
                null,
                "Projector fault",
                TicketPriority.CRITICAL,
                TicketStatus.IN_PROGRESS,
                "tech-a",
                at("2026-12-21T12:00"),
                SlaState.BREACHED, null));
    }

    @Test
    void acceptsOldTicketsThatHaveAPriorityButNoDeadline() {
        // Tickets that were classified before the deadline was added in #6.
        Ticket old = working("Old critical", TicketPriority.CRITICAL, "2026-12-21T08:00", "tech-a");
        ReflectionTestUtils.setField(old, "resolutionDeadline", null);
        working("Critical due 13:00", TicketPriority.CRITICAL, "2026-12-21T09:00", "tech-a");

        assertThat(summary().byPriority()).containsEntry("CRITICAL", 2);
        assertThat(summary().bySlaState()).isEqualTo(slaStates(1, 0, 0));
        assertThat(summary().urgentTickets()).extracting(UrgentTicket::title)
                .containsExactly("Critical due 13:00", "Old critical");
    }

    private DashboardSummary summary() {
        return DashboardSummary.of(tickets, policy, NOW);
    }

    private Ticket newTicket(String title) {
        Ticket ticket = Ticket.create(title, "Description", "staff-12", at("2026-12-18T08:30"));
        tickets.add(ticket);
        return ticket;
    }

    private Ticket working(String title, TicketPriority priority, String classifiedAt, String technicianId) {
        Ticket ticket = newTicket(title);
        ticket.assignTo(technicianId, technicianId, at(classifiedAt));
        ticket.classify(TicketCategory.HARDWARE, priority, at(classifiedAt), policy);
        ticket.startWork(technicianId, at(classifiedAt));
        return ticket;
    }

    /** Resolved after its deadline, so it would be breached if finished tickets were counted. */
    private Ticket resolved(String title, String technicianId) {
        Ticket ticket = working(title, TicketPriority.CRITICAL, "2026-12-21T05:00", technicianId);
        ticket.resolve("Replaced the broken cable", technicianId, at("2026-12-21T10:00"));
        return ticket;
    }

    private static Map<String, Integer> slaStates(int onTrack, int atRisk, int breached) {
        return Map.of("ON_TRACK", onTrack, "AT_RISK", atRisk, "BREACHED", breached);
    }

    private static Instant at(String istanbulTime) {
        return LocalDateTime.parse(istanbulTime).atZone(ISTANBUL).toInstant();
    }
}
