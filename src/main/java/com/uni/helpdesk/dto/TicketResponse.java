package com.uni.helpdesk.dto;

import com.uni.helpdesk.domain.SlaState;
import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.TicketCategory;
import com.uni.helpdesk.domain.TicketPriority;
import com.uni.helpdesk.domain.TicketStatus;
import java.time.Instant;

/**
 * API representation of a help desk ticket.
 */
public record TicketResponse(
        Long id,
        String title,
        String description,
        String requesterId,
        String assigneeId,
        TicketCategory category,
        TicketPriority priority,
        TicketStatus status,
        Instant createdAt,
        Instant updatedAt,
        long version,
        Instant resolutionDeadline,
        SlaState slaState,
        String resolutionNote,
        Instant resolvedAt,
        Instant onHoldSince,
        long pausedSeconds,
        int reopenCount,
        Instant firstResponseDeadline,
        Instant firstResponseAt,
        Boolean firstResponseLate,
        Instant escalatedAt) {

    public static TicketResponse from(Ticket ticket, SlaState slaState, Boolean firstResponseLate) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getRequesterId(),
                ticket.getAssigneeId(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                ticket.getVersion(),
                ticket.getResolutionDeadline(),
                slaState,
                ticket.getResolutionNote(),
                ticket.getResolvedAt(),
                ticket.getOnHoldSince(),
                ticket.getPausedTime().toSeconds(),
                ticket.getReopenCount(),
                ticket.getFirstResponseDeadline(),
                ticket.getFirstResponseAt(),
                firstResponseLate,
                ticket.getEscalatedAt());
    }
}
