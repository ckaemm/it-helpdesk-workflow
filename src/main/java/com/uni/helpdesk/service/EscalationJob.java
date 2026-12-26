package com.uni.helpdesk.service;

import com.uni.helpdesk.domain.SlaPolicy;
import com.uni.helpdesk.repository.TicketRepository;
import java.time.Clock;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Escalates overdue urgent tickets to the supervisor (REQ-16).
 */
@Component
public class EscalationJob {
    private static final Logger LOG = LoggerFactory.getLogger(EscalationJob.class);

    private final TicketRepository tickets;
    private final SlaPolicy slaPolicy;
    private final Clock clock;
    private final TransactionTemplate transaction;

    public EscalationJob(TicketRepository tickets, SlaPolicy slaPolicy, Clock clock,
            PlatformTransactionManager manager) {
        this.tickets = tickets;
        this.slaPolicy = slaPolicy;
        this.clock = clock;
        this.transaction = new TransactionTemplate(manager);
    }

    @Scheduled(cron = "30 * * * * *")
    public void escalateOverdueTickets() {
        Instant now = clock.instant();
        for (Long id : tickets.findIdsToCheckForEscalation(now)) {
            // The ticket checks the rule again, so a change by a user in the meantime is not overwritten.
            try {
                transaction.executeWithoutResult(tx -> tickets.findById(id)
                        .ifPresent(ticket -> ticket.escalateIfOverdue(now, slaPolicy)));
            } catch (OptimisticLockingFailureException conflict) {
                LOG.debug("Ticket {} changed during the escalation. Checking it again on the next run.", id);
            }
        }
    }
}
