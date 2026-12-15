package com.uni.helpdesk.repository;

import com.uni.helpdesk.domain.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Persistence repository for {@link Ticket} entities.
 */
public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
