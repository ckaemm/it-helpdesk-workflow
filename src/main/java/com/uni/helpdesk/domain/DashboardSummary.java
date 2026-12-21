package com.uni.helpdesk.domain;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Numbers and urgent tickets for the service dashboard (REQ-07).
 */
public record DashboardSummary(
        Map<String, Integer> byStatus,
        Map<String, Integer> byPriority,
        Map<String, Integer> bySlaState,
        Map<String, Integer> onHoldBySlaState,
        List<UrgentTicket> urgentTickets,
        Map<String, Integer> byTechnician,
        int unassigned) {

    /**
     * One open ticket that is critical or breached.
     */
    public record UrgentTicket(
            Long id,
            String title,
            TicketPriority priority,
            TicketStatus status,
            String assigneeId,
            Instant resolutionDeadline,
            SlaState slaState) {
    }

    // Scaffold for the REQ-07 red step: nothing is counted yet.
    public static DashboardSummary of(List<Ticket> tickets, SlaPolicy slaPolicy, Instant now) {
        return new DashboardSummary(Map.of(), Map.of(), Map.of(), Map.of(), List.of(), Map.of(), 0);
    }
}
