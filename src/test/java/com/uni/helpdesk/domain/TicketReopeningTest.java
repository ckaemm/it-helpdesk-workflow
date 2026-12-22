package com.uni.helpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Reopening rules of REQ-06 and decision table DT-3. Istanbul is three hours ahead of UTC.
 */
class TicketReopeningTest {

    // Thursday 2026-12-17 at 10:00 in Istanbul. The window ends on Tuesday 2026-12-22 at 10:00.
    private static final Instant RESOLVED_AT = Instant.parse("2026-12-17T07:00:00Z");
    private static final Instant WINDOW_END = Instant.parse("2026-12-22T07:00:00Z");
    // Friday at 10:00. The first HIGH deadline of 8 working hours ends at this moment.
    private static final Instant FRIDAY = Instant.parse("2026-12-18T07:00:00Z");

    private final WorkingHoursCalendar calendar = new WorkingHoursCalendar();
    private final SlaPolicy policy = new SlaPolicy(calendar);
    private final Ticket ticket = Ticket.create("Lamp fault", "No picture", "owner", RESOLVED_AT);

    @BeforeEach
    void resolveTicket() {
        ticket.assignTo("tech", "boss", RESOLVED_AT);
        ticket.classify(TicketCategory.HARDWARE, TicketPriority.HIGH, RESOLVED_AT, policy);
        ticket.startWork("tech", RESOLVED_AT);
        ticket.resolve("Replaced the lamp", "tech", RESOLVED_AT);
    }

    @Test
    void ownerCanReopenExactlyAtTheEndOfTheWindow() {
        ticket.reopen("owner", WINDOW_END, calendar, policy);

        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.REOPENED);
        assertThat(ticket.getReopenCount()).isEqualTo(1);
        assertThat(ticket.getAssigneeId()).isEqualTo("tech");
        StatusChange last = ticket.getHistory().get(ticket.getHistory().size() - 1);
        assertThat(last.oldStatus()).isEqualTo(TicketStatus.RESOLVED);
        assertThat(last.newStatus()).isEqualTo(TicketStatus.REOPENED);
        assertThat(last.changedBy()).isEqualTo("owner");
        assertThat(last.changedAt()).isEqualTo(WINDOW_END);
    }

    @Test
    void reopeningOneSecondAfterTheWindowIsRejected() {
        assertThatThrownBy(() -> ticket.reopen("owner", WINDOW_END.plusSeconds(1), calendar, policy))
                .isInstanceOf(TicketConflictException.class)
                .hasMessageContaining("open a new ticket");

        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.RESOLVED);
        assertThat(ticket.getReopenCount()).isZero();
        assertThat(ticket.getHistory()).hasSize(3);
    }

    @ParameterizedTest
    @EnumSource(value = TicketStatus.class, names = "RESOLVED", mode = EnumSource.Mode.EXCLUDE)
    void onlyResolvedTicketsCanBeReopened(TicketStatus status) {
        ReflectionTestUtils.setField(ticket, "status", status);

        assertThatThrownBy(() -> ticket.reopen("owner", RESOLVED_AT.plusSeconds(60), calendar, policy))
                .isInstanceOf(TicketConflictException.class);

        assertThat(ticket.getStatus()).isEqualTo(status);
        assertThat(ticket.getReopenCount()).isZero();
        assertThat(ticket.getHistory()).hasSize(3);
    }

    @Test
    void thirdReopeningIsRejectedInsideTheWindow() {
        Instant now = RESOLVED_AT.plusSeconds(60);
        ticket.reopen("owner", now, calendar, policy);
        ticket.resolve("Replaced the cable", "tech", now);
        ticket.reopen("owner", now, calendar, policy);
        assertThat(ticket.getReopenCount()).isEqualTo(2);
        ticket.resolve("Replaced the projector", "tech", now);

        assertThatThrownBy(() -> ticket.reopen("owner", now, calendar, policy))
                .isInstanceOf(TicketConflictException.class)
                .hasMessageContaining("open a new ticket");

        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.RESOLVED);
        assertThat(ticket.getReopenCount()).isEqualTo(2);
        assertThat(ticket.getHistory()).hasSize(7);
    }

    @Test
    void resolutionTimeStartsAgainWithTheSamePriority() {
        assertThat(ticket.getResolutionDeadline()).isEqualTo(FRIDAY);

        ticket.reopen("owner", FRIDAY, calendar, policy);

        // 8 working hours from Friday at 10:00 end on Monday at 10:00.
        assertThat(ticket.getPriority()).isEqualTo(TicketPriority.HIGH);
        assertThat(ticket.getResolutionDeadline()).isEqualTo(Instant.parse("2026-12-21T07:00:00Z"));
        assertThat(policy.stateOf(ticket, FRIDAY)).isEqualTo(SlaState.ON_TRACK);
    }

    @Test
    void loweredPriorityCountsFromTheReopening() {
        ticket.reopen("owner", FRIDAY, calendar, policy);

        ticket.classify(TicketCategory.HARDWARE, TicketPriority.MEDIUM, FRIDAY.plusSeconds(3600), policy);

        // 16 working hours from Friday at 10:00, not from the first classification on Thursday.
        assertThat(ticket.getResolutionDeadline()).isEqualTo(Instant.parse("2026-12-22T07:00:00Z"));
    }
}
