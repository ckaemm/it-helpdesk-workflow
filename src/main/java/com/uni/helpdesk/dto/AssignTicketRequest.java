package com.uni.helpdesk.dto;

/**
 * Request to assign a ticket. The version is the one the caller has seen.
 */
public record AssignTicketRequest(String technicianId, Long version) {
}
