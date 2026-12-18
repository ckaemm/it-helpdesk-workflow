package com.uni.helpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class TicketLifecycleTest {
    private static final Instant NOW = Instant.parse("2026-12-18T13:30:00Z");
    private final Ticket ticket = Ticket.create("Lamp fault", "No picture", "owner", NOW);
    private final SlaPolicy policy = new SlaPolicy(new WorkingHoursCalendar());

    @BeforeEach
    void assignAndClassify() {
        ticket.assignTo("tech", "boss", NOW);
        ticket.classify(TicketCategory.HARDWARE, TicketPriority.HIGH, NOW, policy);
    }

    @Test
    void holdAndResolutionRequireActiveWork() {
        assertThatThrownBy(() -> ticket.hold("Parts", "tech", NOW, policy))
                .isInstanceOf(TicketConflictException.class);
        assertThatThrownBy(() -> ticket.resolve("Replaced the lamp", "tech", NOW))
                .isInstanceOf(TicketConflictException.class);
        assertThat(ticket.getHistory()).hasSize(1);
    }

    @Test
    void resumeCreditsOnlyWorkingTimeAndRepeatingItFails() {
        ticket.startWork("tech", NOW);
        ticket.hold("Parts", "tech", NOW, policy);
        Instant monday = Instant.parse("2026-12-21T06:30:00Z");
        ticket.resume("tech", monday, policy);
        assertThat(ticket.getResolutionDeadline()).isEqualTo(Instant.parse("2026-12-22T06:30:00Z"));
        assertThatThrownBy(() -> ticket.resume("tech", monday, policy))
                .isInstanceOf(TicketConflictException.class);
        assertThat(ticket.getHistory()).extracting(StatusChange::newStatus)
                .containsExactly(TicketStatus.ASSIGNED, TicketStatus.IN_PROGRESS,
                        TicketStatus.ON_HOLD, TicketStatus.IN_PROGRESS);
    }

    @Test
    void reopenedWorkCanStartOrResolveDirectlyAndHistoryIsReadOnly() {
        ReflectionTestUtils.setField(ticket, "status", TicketStatus.REOPENED);
        ticket.startWork("tech", NOW);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
        ticket.resolve("Replaced the lamp", "tech", NOW);
        ReflectionTestUtils.setField(ticket, "status", TicketStatus.REOPENED);
        ticket.resolve("Replaced the wiring", "boss", NOW.plusSeconds(60));
        assertThat(ticket.getResolvedAt()).isEqualTo(NOW.plusSeconds(60));
        ticket.close("owner", false, null, NOW.plusSeconds(70));
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.CLOSED);
        assertThatThrownBy(() -> ticket.getHistory().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void systemClosesOnlyAfterTheCutoffAndOnlyOnce() {
        var calendar = new WorkingHoursCalendar();
        ticket.startWork("tech", NOW);
        ticket.resolve("Replaced the lamp", "tech", NOW);
        Instant cutoff = Instant.parse("2026-12-23T13:30:00Z");
        ticket.closeIfExpired(cutoff, calendar);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.RESOLVED);
        ticket.closeIfExpired(cutoff.plusSeconds(1), calendar);
        ticket.closeIfExpired(cutoff.plusSeconds(60), calendar);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.CLOSED);
        assertThat(ticket.getHistory()).hasSize(4);
        assertThat(ticket.getHistory().get(3).changedBy()).isEqualTo("SYSTEM");
        assertThat(ticket.getUpdatedAt()).isEqualTo(cutoff.plusSeconds(1));
    }
}
