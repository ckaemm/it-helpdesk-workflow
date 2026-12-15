package com.uni.helpdesk.domain;

/**
 * Lifecycle states of an IT help desk ticket.
 */
public enum TicketStatus {
    NEW,
    ASSIGNED,
    IN_PROGRESS,
    ON_HOLD,
    RESOLVED,
    REOPENED,
    CLOSED
}
