package com.uni.helpdesk.service;

import com.uni.helpdesk.domain.InvalidTicketException;
import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.TicketNotFoundException;
import com.uni.helpdesk.domain.TicketStatus;
import com.uni.helpdesk.repository.TicketRepository;
import java.time.Clock;
import java.time.Instant;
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
        if (title == null || title.isBlank()) {
            throw new InvalidTicketException("Ticket title must not be blank.");
        }
        if (description == null || description.isBlank()) {
            throw new InvalidTicketException("Ticket description must not be blank.");
        }
        if (requesterId == null || requesterId.isBlank()) {
            throw new InvalidTicketException("Ticket requesterId must not be blank.");
        }

        Instant now = clock.instant();
        Ticket ticket = new Ticket(
                title.trim(),
                description.trim(),
                requesterId.trim(),
                TicketStatus.NEW,
                now,
                now);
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
