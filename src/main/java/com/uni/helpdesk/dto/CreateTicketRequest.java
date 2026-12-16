package com.uni.helpdesk.dto;

/**
 * Request payload for creating a new help desk ticket.
 */
public record CreateTicketRequest(
        String title,
        String description,
        String requesterId) {
}
