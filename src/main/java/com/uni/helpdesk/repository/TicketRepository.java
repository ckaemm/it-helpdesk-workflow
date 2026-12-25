package com.uni.helpdesk.repository;

import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.TicketStatus;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Persistence repository for {@link Ticket} entities.
 */
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    interface Resolution {
        Long getId();
        Instant getResolvedAt();
    }

    List<Resolution> findAllByStatus(TicketStatus status);

    /**
     * Returns open tickets whose saved deadline has passed. The ticket decides if it is really escalated.
     */
    @Query("""
            select t.id from Ticket t
            where t.escalatedAt is null and t.resolutionDeadline <= :now
              and t.status not in (com.uni.helpdesk.domain.TicketStatus.RESOLVED,
                                   com.uni.helpdesk.domain.TicketStatus.CLOSED)
            """)
    List<Long> findIdsToCheckForEscalation(Instant now);
}
