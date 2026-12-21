package com.uni.helpdesk.service;

import com.uni.helpdesk.domain.DashboardSummary;
import com.uni.helpdesk.domain.SlaPolicy;
import com.uni.helpdesk.domain.UnauthorizedRoleException;
import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.repository.TicketRepository;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reads the dashboard summary for technicians and supervisors.
 */
@Service
public class DashboardService {

    private final TicketRepository ticketRepository;
    private final Clock clock;
    private final SlaPolicy slaPolicy;

    public DashboardService(TicketRepository ticketRepository, Clock clock, SlaPolicy slaPolicy) {
        this.ticketRepository = ticketRepository;
        this.clock = clock;
        this.slaPolicy = slaPolicy;
    }

    @Transactional(readOnly = true)
    public DashboardSummary getSummary(UserRole callerRole) {
        if (callerRole == null || !callerRole.canManageTickets()) {
            throw new UnauthorizedRoleException("Only technicians or supervisors can see the dashboard.");
        }
        return DashboardSummary.of(ticketRepository.findAll(), slaPolicy, clock.instant());
    }
}
