package com.uni.helpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class TicketStartTest {
    private static final Instant CREATED = Instant.parse("2026-12-21T07:00:00Z");
    private final Ticket ticket = Ticket.create("Lamp fault", "No picture", "owner", CREATED);
    private final SlaPolicy policy = new SlaPolicy(new WorkingHoursCalendar());

    @Test
    void startingWorkPreservesClassificationDeadlineAndAssignee() {
        ticket.assignTo("tech-a", "tech-a", CREATED);
        ticket.classify(TicketCategory.HARDWARE, TicketPriority.HIGH, CREATED, policy);
        Instant deadline = ticket.getResolutionDeadline();

        ticket.startWork("tech-a", CREATED.plusSeconds(90));

        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
        assertThat(ticket.getUpdatedAt()).isEqualTo(CREATED.plusSeconds(90));
        assertThat(ticket.getResolutionDeadline()).isEqualTo(deadline);
        assertThat(ticket.getAssigneeId()).isEqualTo("tech-a");
    }

    @Test
    void classificationAloneDoesNotAllowWork() {
        ticket.classify(TicketCategory.HARDWARE, TicketPriority.HIGH, CREATED, policy);
        assertThatThrownBy(() -> ticket.startWork("tech-a", CREATED.plusSeconds(30)))
                .isInstanceOf(TicketConflictException.class);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.NEW);
        assertThat(ticket.getUpdatedAt()).isEqualTo(CREATED);
    }

    @Test
    void assignmentAloneDoesNotAllowWork() {
        ticket.assignTo("tech-a", "tech-a", CREATED);
        assertThatThrownBy(() -> ticket.startWork("tech-a", CREATED.plusSeconds(30)))
                .isInstanceOf(TicketConflictException.class);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.ASSIGNED);
        assertThat(ticket.getUpdatedAt()).isEqualTo(CREATED);
    }
}
