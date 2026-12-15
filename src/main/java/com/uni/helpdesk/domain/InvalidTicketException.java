package com.uni.helpdesk.domain;

/**
 * Thrown when a ticket creation or transition violates a domain validation rule.
 */
public class InvalidTicketException extends RuntimeException {

    public InvalidTicketException(String message) {
        super(message);
    }
}
