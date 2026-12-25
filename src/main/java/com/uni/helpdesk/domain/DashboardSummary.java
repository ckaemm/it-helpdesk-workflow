package com.uni.helpdesk.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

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
            SlaState slaState,
            Instant escalatedAt) {

        private static UrgentTicket from(Ticket ticket, SlaState slaState) {
            return new UrgentTicket(
                    ticket.getId(),
                    ticket.getTitle(),
                    ticket.getPriority(),
                    ticket.getStatus(),
                    ticket.getAssigneeId(),
                    ticket.getResolutionDeadline(),
                    slaState,
                    ticket.getEscalatedAt());
        }
    }

    private static final String UNCLASSIFIED = "UNCLASSIFIED";

    // Breached critical tickets first, then other breached tickets, then the remaining critical tickets.
    private static final Comparator<UrgentTicket> URGENT_ORDER = Comparator
            .comparing((UrgentTicket ticket) -> ticket.slaState() != SlaState.BREACHED)
            .thenComparing(ticket -> ticket.priority() != TicketPriority.CRITICAL)
            .thenComparing(UrgentTicket::resolutionDeadline, Comparator.nullsLast(Comparator.naturalOrder()));

    /**
     * Counts all tickets by status and only open tickets for everything else.
     */
    public static DashboardSummary of(List<Ticket> tickets, SlaPolicy slaPolicy, Instant now) {
        Map<String, Integer> byStatus = zeroForEach(TicketStatus.values());
        Map<String, Integer> byPriority = zeroForEach(TicketPriority.values());
        byPriority.put(UNCLASSIFIED, 0);
        Map<String, Integer> bySlaState = zeroForEach(SlaState.values());
        Map<String, Integer> onHoldBySlaState = zeroForEach(SlaState.values());
        List<UrgentTicket> urgentTickets = new ArrayList<>();
        Map<String, Integer> byTechnician = new TreeMap<>();
        int unassigned = 0;

        for (Ticket ticket : tickets) {
            addOne(byStatus, ticket.getStatus().name());
            if (ticket.isFinished()) {
                continue;
            }
            if (ticket.getAssigneeId() == null) {
                unassigned++;
            } else {
                addOne(byTechnician, ticket.getAssigneeId());
            }
            if (ticket.getPriority() == null) {
                addOne(byPriority, UNCLASSIFIED);
                continue;
            }
            addOne(byPriority, ticket.getPriority().name());
            SlaState slaState = slaPolicy.stateOf(ticket, now);
            // Tickets that were classified before the deadline was added have no SLA state.
            if (slaState != null) {
                addOne(bySlaState, slaState.name());
                if (ticket.getStatus() == TicketStatus.ON_HOLD) {
                    addOne(onHoldBySlaState, slaState.name());
                }
            }
            if (ticket.getPriority() == TicketPriority.CRITICAL || slaState == SlaState.BREACHED) {
                urgentTickets.add(UrgentTicket.from(ticket, slaState));
            }
        }
        urgentTickets.sort(URGENT_ORDER);
        return new DashboardSummary(
                byStatus, byPriority, bySlaState, onHoldBySlaState, urgentTickets, byTechnician, unassigned);
    }

    private static Map<String, Integer> zeroForEach(Enum<?>[] values) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Enum<?> value : values) {
            counts.put(value.name(), 0);
        }
        return counts;
    }

    private static void addOne(Map<String, Integer> counts, String key) {
        counts.merge(key, 1, Integer::sum);
    }
}
