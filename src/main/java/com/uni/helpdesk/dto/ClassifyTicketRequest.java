package com.uni.helpdesk.dto;

import com.uni.helpdesk.domain.TicketCategory;
import com.uni.helpdesk.domain.TicketPriority;

/**
 * Request payload for classifying a ticket's category and priority. The version is the one the caller has seen.
 */
public record ClassifyTicketRequest(
        TicketCategory category,
        TicketPriority priority,
        Long version) {
}
