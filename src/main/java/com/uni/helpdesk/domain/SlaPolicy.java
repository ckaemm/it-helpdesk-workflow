package com.uni.helpdesk.domain;

import java.time.Duration;
import java.time.Instant;

/**
 * Calculates resolution deadlines and the SLA state of a ticket (SRS section 5, DT-2).
 */
public class SlaPolicy {

    private static final Duration AT_RISK_LIMIT = Duration.ofMinutes(30);

    private final WorkingHoursCalendar calendar;

    public SlaPolicy(WorkingHoursCalendar calendar) {
        this.calendar = calendar;
    }

    /**
     * Returns the deadline of a ticket that gets the given priority now. The ticket itself is not changed.
     */
    public Instant deadlineAfterClassification(Ticket ticket, TicketPriority newPriority, Instant now) {
        Instant oldDeadline = ticket.getResolutionDeadline();
        if (oldDeadline == null) {
            return resolutionDeadline(newPriority, now);
        }
        int change = newPriority.compareTo(ticket.getPriority());
        boolean deadlinePassed = !now.isBefore(oldDeadline);
        if (change == 0 || deadlinePassed) {
            return oldDeadline;
        }
        if (change < 0) {
            // Lowered: never earlier than the current deadline.
            Instant fromStart = addTime(newPriority, ticket.getResolutionStart(),
                    resolutionTarget(newPriority).plus(holdCreditAtPriority(ticket, newPriority, now)));
            return fromStart.isAfter(oldDeadline) ? fromStart : oldDeadline;
        }
        // Raised: never later than the current deadline.
        Instant newDeadline = resolutionDeadline(newPriority, now);
        return newDeadline.isBefore(oldDeadline) ? newDeadline : oldDeadline;
    }

    // A downgrade replays the hold intervals on the new calendar, including any open hold.
    private Duration holdCreditAtPriority(Ticket ticket, TicketPriority priority, Instant now) {
        Duration total = Duration.ZERO;
        Instant holdStart = null;
        for (StatusChange change : ticket.getHistory()) {
            if (change.newStatus() == TicketStatus.REOPENED) {
                total = Duration.ZERO;
                holdStart = null;
            } else if (change.newStatus() == TicketStatus.ON_HOLD) {
                holdStart = change.changedAt();
            } else if (change.oldStatus() == TicketStatus.ON_HOLD) {
                total = total.plus(countedTime(priority, holdStart, change.changedAt()));
                holdStart = null;
            }
        }
        return holdStart == null ? total : total.plus(countedTime(priority, holdStart, now));
    }

    /**
     * Returns the time that counts for the priority: all time for CRITICAL, working time for the others.
     */
    public Duration countedTime(TicketPriority priority, Instant start, Instant end) {
        return priority == TicketPriority.CRITICAL
                ? Duration.between(start, end)
                : calendar.workingTimeBetween(start, end);
    }

    /**
     * Returns the SLA state, or null when the ticket has no deadline yet.
     */
    public SlaState stateOf(Ticket ticket, Instant now) {
        Instant deadline = ticket.getResolutionDeadline();
        if (deadline == null) {
            return null;
        }
        if (ticket.getStatus() == TicketStatus.ON_HOLD) {
            return ticket.getFrozenState();
        }
        if (ticket.isFinished()) {
            return ticket.getResolvedAt().isBefore(deadline) ? SlaState.ON_TRACK : SlaState.BREACHED;
        }
        if (!now.isBefore(deadline)) {
            return SlaState.BREACHED;
        }
        Duration remaining = countedTime(ticket.getPriority(), now, deadline);
        return remaining.compareTo(AT_RISK_LIMIT) <= 0 ? SlaState.AT_RISK : SlaState.ON_TRACK;
    }

    Instant resolutionDeadline(TicketPriority priority, Instant start) {
        return addTime(priority, start, resolutionTarget(priority));
    }

    /**
     * Returns when the ticket must be assigned for the first time. The time counts from the creation.
     */
    Instant firstResponseDeadline(TicketPriority priority, Instant createdAt) {
        return addTime(priority, createdAt, firstResponseTarget(priority));
    }

    Instant deadlineAfterHold(TicketPriority priority, Instant deadline, Instant start, Instant end,
            Duration credit) {
        // CH-007 can preserve a future deadline lying entirely outside the working calendar.
        // Freeze its remaining wall-clock interval even when the hold earns no working-time credit.
        if (start.isBefore(deadline) && countedTime(priority, start, deadline).isZero()) {
            return end.plus(Duration.between(start, deadline));
        }
        return addTime(priority, deadline, credit);
    }

    private Instant addTime(TicketPriority priority, Instant start, Duration target) {
        if (target.isZero()) {
            return start;
        }
        return priority == TicketPriority.CRITICAL
                ? start.plus(target)
                : calendar.addWorkingTime(start, target);
    }

    private static Duration firstResponseTarget(TicketPriority priority) {
        return switch (priority) {
            case CRITICAL -> Duration.ofMinutes(15);
            case HIGH -> Duration.ofHours(1);
            case MEDIUM, LOW -> Duration.ofHours(4);
        };
    }

    private static Duration resolutionTarget(TicketPriority priority) {
        return switch (priority) {
            case CRITICAL -> Duration.ofHours(4);
            case HIGH -> Duration.ofHours(8);
            case MEDIUM -> Duration.ofHours(16);
            case LOW -> Duration.ofHours(40);
        };
    }
}
