package com.uni.helpdesk.repository;

import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.TicketStatus;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Persistence repository for {@link Ticket} entities.
 */
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    interface Resolution {
        Long getId();
        Instant getResolvedAt();
    }

    List<Resolution> findAllByStatus(TicketStatus status);
}
