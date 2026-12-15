package com.uni.helpdesk.domain;

/**
 * Thrown when a requested ticket identifier does not exist.
 */
public class TicketNotFoundException extends RuntimeException {

    public TicketNotFoundException(Long id) {
        super("Ticket not found with id: " + id);
    }
}
