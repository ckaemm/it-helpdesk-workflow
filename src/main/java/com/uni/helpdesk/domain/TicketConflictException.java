package com.uni.helpdesk.domain;

/**
 * Thrown when the current state or version of a ticket does not allow the requested change.
 */
public class TicketConflictException extends RuntimeException {

    public TicketConflictException(String message) {
        super(message);
    }
}
