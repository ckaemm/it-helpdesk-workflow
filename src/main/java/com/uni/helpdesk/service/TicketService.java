package com.uni.helpdesk.service;

import com.uni.helpdesk.domain.InvalidTicketException;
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
        if (callerRole == null || callerRole == UserRole.REQUESTER) {
            throw new UnauthorizedRoleException("Only technicians or supervisors can classify tickets.");
        }
        if (category == null) {
            throw new InvalidTicketException("Ticket category is required.");
        }
        if (priority == null) {
            throw new InvalidTicketException("Ticket priority is required.");
        }

        Ticket ticket = getTicket(id);
        ticket.setCategory(category);
        ticket.setPriority(priority);
        ticket.setUpdatedAt(clock.instant());
        return ticketRepository.save(ticket);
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
