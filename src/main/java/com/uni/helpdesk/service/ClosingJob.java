package com.uni.helpdesk.service;

import com.uni.helpdesk.domain.TicketStatus;
import com.uni.helpdesk.domain.WorkingHoursCalendar;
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

@Component
public class ClosingJob {
    private static final Logger LOG = LoggerFactory.getLogger(ClosingJob.class);

    private final TicketRepository tickets;
    private final WorkingHoursCalendar calendar;
    private final Clock clock;
    private final TransactionTemplate transaction;

    public ClosingJob(TicketRepository tickets, WorkingHoursCalendar calendar, Clock clock,
            PlatformTransactionManager manager) {
        this.tickets = tickets;
        this.calendar = calendar;
        this.clock = clock;
        this.transaction = new TransactionTemplate(manager);
    }

    @Scheduled(cron = "0 * * * * *")
    public void closeExpiredTickets() {
        Instant now = clock.instant();
        for (var candidate : tickets.findAllByStatus(TicketStatus.RESOLVED)) {
            if (!now.isAfter(calendar.reopeningCutoff(candidate.getResolvedAt()))) {
                continue;
            }
            // Recheck inside a separate transaction so a concurrent change affects only one ticket.
            try {
                transaction.executeWithoutResult(tx -> tickets.findById(candidate.getId())
                        .ifPresent(ticket -> ticket.closeIfExpired(now, calendar)));
            } catch (OptimisticLockingFailureException conflict) {
                LOG.debug("Ticket {} changed during closure. Rechecking on the next run.", candidate.getId());
            }
        }
    }
}
