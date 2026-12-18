package com.uni.helpdesk.service;

import com.uni.helpdesk.domain.InvalidTicketException;
import com.uni.helpdesk.domain.SlaPolicy;
import com.uni.helpdesk.domain.SlaState;
import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.TicketCategory;
import com.uni.helpdesk.domain.TicketConflictException;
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
    private final SlaPolicy slaPolicy;

    public TicketService(TicketRepository ticketRepository, Clock clock, SlaPolicy slaPolicy) {
        this.ticketRepository = ticketRepository;
        this.clock = clock;
        this.slaPolicy = slaPolicy;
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
        ticket.classify(category, priority, clock.instant(), slaPolicy);
        return ticketRepository.save(ticket);
    }

    /**
     * Assigns or reassigns a ticket. The checks run in the order of the SRS (section 5, DT-1).
     */
    public Ticket assignTicket(
            Long id, String technicianId, Long expectedVersion, String callerId, UserRole callerRole) {
        Ticket ticket = getTicket(id);
        requireAssignPermission(callerId, callerRole);
        String newAssigneeId = Ticket.requireValidAssigneeId(technicianId);
        if (expectedVersion == null) {
            throw new InvalidTicketException("Ticket version is required.");
        }
        boolean isTechnician = callerRole == UserRole.TECHNICIAN;
        if (isTechnician && !newAssigneeId.equals(callerId.trim())) {
            throw new UnauthorizedRoleException("Technicians can assign tickets only to themselves.");
        }
        requireCurrentVersion(ticket, expectedVersion);
        if (isTechnician && ticket.getAssigneeId() != null) {
            throw new UnauthorizedRoleException("Only supervisors can reassign a ticket.");
        }
        ticket.assignTo(newAssigneeId, clock.instant());
        return ticketRepository.save(ticket);
    }

    public Ticket startWork(Long id, Long expectedVersion, String callerId, UserRole callerRole) {
        Ticket ticket = getTicket(id);
        if (callerRole == null || !callerRole.canManageTickets() || callerId == null || callerId.isBlank()) {
            throw new UnauthorizedRoleException("Starting work requires a technician or supervisor with a user ID.");
        }
        if (callerRole == UserRole.TECHNICIAN && !callerId.trim().equals(ticket.getAssigneeId())) {
            throw new UnauthorizedRoleException("Only the assignee or a supervisor can start work.");
        }
        if (expectedVersion == null) {
            throw new InvalidTicketException("Ticket version is required.");
        }
        requireCurrentVersion(ticket, expectedVersion);
        ticket.startWork(clock.instant());
        return ticketRepository.save(ticket);
    }

    private static void requireAssignPermission(String callerId, UserRole callerRole) {
        if (callerRole == null || !callerRole.canManageTickets()) {
            throw new UnauthorizedRoleException("Only technicians or supervisors can assign tickets.");
        }
        if (callerId == null || callerId.isBlank()) {
            throw new UnauthorizedRoleException("The user ID of the caller is required to assign a ticket.");
        }
    }

    private static void requireCurrentVersion(Ticket ticket, long expectedVersion) {
        if (expectedVersion != ticket.getVersion()) {
            throw new TicketConflictException(TicketConflictException.CHANGED_BY_ANOTHER_USER);
        }
    }

    @Transactional(readOnly = true)
    public Ticket getTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
    }

    /**
     * Returns the SLA state of the ticket at this moment, or null when it has no deadline yet.
     */
    public SlaState slaStateOf(Ticket ticket) {
        return slaPolicy.stateOf(ticket, clock.instant());
    }

    @Transactional(readOnly = true)
    public List<Ticket> listTickets() {
        return ticketRepository.findAll();
    }
}
