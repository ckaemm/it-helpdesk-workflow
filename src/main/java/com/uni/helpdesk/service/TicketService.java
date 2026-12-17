package com.uni.helpdesk.service;

import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.TicketCategory;
import com.uni.helpdesk.domain.TicketNotFoundException;
import com.uni.helpdesk.domain.TicketPriority;
import com.uni.helpdesk.domain.UnauthorizedRoleException;
import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.repository.TicketRepository;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service coordinating ticket lifecycle operations.
 */
@Service
@Transactional
public class TicketService {

    private final TicketRepository ticketRepository;
    private final Clock clock;

    public TicketService(TicketRepository ticketRepository, Clock clock) {
        this.ticketRepository = ticketRepository;
        this.clock = clock;
    }

    public Ticket createTicket(String title, String description, String requesterId) {
        Ticket ticket = Ticket.create(title, description, requesterId, clock.instant());
        return ticketRepository.save(ticket);
    }

    public Ticket classifyTicket(Long id, TicketCategory category, TicketPriority priority, UserRole callerRole) {
        if (callerRole == null || !callerRole.canManageTickets()) {
            throw new UnauthorizedRoleException("Only technicians or supervisors can classify tickets.");
        }

        Ticket ticket = getTicket(id);
        ticket.classify(category, priority, clock.instant());
        return ticketRepository.save(ticket);
    }

    public Ticket assignTicket(
            Long id, String technicianId, Long expectedVersion, String callerId, UserRole callerRole) {
        // Scaffold for the REQ-02 red step: no assignment rule is implemented yet.
        return getTicket(id);
    }

    @Transactional(readOnly = true)
    public Ticket getTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Ticket> listTickets() {
        return ticketRepository.findAll();
    }
}
