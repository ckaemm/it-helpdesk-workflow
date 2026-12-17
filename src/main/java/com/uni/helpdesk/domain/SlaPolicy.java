package com.uni.helpdesk.domain;

import java.time.Duration;
import java.time.Instant;

/**
 * Calculates resolution deadlines and the SLA state of a ticket.
 */
public class SlaPolicy {

    private final WorkingHoursCalendar calendar;

    public SlaPolicy(WorkingHoursCalendar calendar) {
        this.calendar = calendar;
    }

    // Scaffold for the REQ-03 red step: no deadline rule is implemented yet.

    public Duration countedTime(TicketPriority priority, Instant start, Instant end) {
        return Duration.ZERO;
    }

    public SlaState stateOf(Ticket ticket, Instant now) {
        return SlaState.ON_TRACK;
    }
}
