package com.uni.helpdesk.service;

import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.repository.TicketRepository;
import java.time.Clock;
import org.springframework.stereotype.Service;

/**
 * Application service coordinating ticket lifecycle operations.
 */
@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final Clock clock;

    public TicketService(TicketRepository ticketRepository, Clock clock) {
        this.ticketRepository = ticketRepository;
        this.clock = clock;
    }

    public Ticket createTicket(String title, String description, String requesterId) {
        return new Ticket();
    }
}
