package com.uni.helpdesk.domain;

/**
 * Thrown when the current state or version of a ticket does not allow the requested change.
 */
public class TicketConflictException extends RuntimeException {

    public static final String CHANGED_BY_ANOTHER_USER =
            "The ticket was changed by another user. Reload it and try again.";

    public TicketConflictException(String message) {
        super(message);
    }
}
