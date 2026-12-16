package com.uni.helpdesk.dto;

import com.uni.helpdesk.domain.TicketCategory;
import com.uni.helpdesk.domain.TicketPriority;

/**
 * Request payload for classifying a ticket's category and priority.
 */
public record ClassifyTicketRequest(
        TicketCategory category,
        TicketPriority priority) {
}
