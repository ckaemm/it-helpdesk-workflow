package com.uni.helpdesk.service;

import com.uni.helpdesk.domain.InvalidTicketException;
import com.uni.helpdesk.domain.SlaPolicy;
import com.uni.helpdesk.domain.SlaState;
import com.uni.helpdesk.domain.StatusChange;
import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.TicketCategory;
import com.uni.helpdesk.domain.TicketConflictException;
import com.uni.helpdesk.domain.TicketNotFoundException;
import com.uni.helpdesk.domain.TicketPriority;
import com.uni.helpdesk.domain.UnauthorizedRoleException;
import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.domain.WorkingHoursCalendar;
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
    private final WorkingHoursCalendar calendar;

    public TicketService(
            TicketRepository ticketRepository, Clock clock, SlaPolicy slaPolicy, WorkingHoursCalendar calendar) {
        this.ticketRepository = ticketRepository;
        this.clock = clock;
        this.slaPolicy = slaPolicy;
        this.calendar = calendar;
    }

    public Ticket createTicket(String title, String description, String requesterId) {
        Ticket ticket = Ticket.create(title, description, requesterId, clock.instant());
        return ticketRepository.save(ticket);
    }

    public Ticket classifyTicket(
            Long id, TicketCategory category, TicketPriority priority, Long expectedVersion, UserRole callerRole) {
        if (callerRole == null || !callerRole.canManageTickets()) {
            throw new UnauthorizedRoleException("Only technicians or supervisors can classify tickets.");
        }

        Ticket ticket = getTicket(id);
        if (expectedVersion != null) {
            requireCurrentVersion(ticket, expectedVersion);
        }
        ticket.classify(category, priority, clock.instant(), slaPolicy);
        return ticketRepository.save(ticket);
    }

    /**
     * Assigns or reassigns a ticket. The checks run in the order of the SRS (section 5, DT-1).
     */
    public Ticket assignTicket(
            Long id, String technicianId, Long expectedVersion, String callerId, UserRole callerRole) {
        Ticket ticket = getTicket(id);
        requireStaffIdentity(callerId, callerRole, "assign tickets");
        String newAssigneeId = Ticket.requireValidAssigneeId(technicianId);
        requireVersion(expectedVersion);
        boolean isTechnician = callerRole == UserRole.TECHNICIAN;
        if (isTechnician && !newAssigneeId.equals(callerId.trim())) {
            throw new UnauthorizedRoleException("Technicians can assign tickets only to themselves.");
        }
        requireCurrentVersion(ticket, expectedVersion);
        if (isTechnician && ticket.getAssigneeId() != null) {
            throw new UnauthorizedRoleException("Only supervisors can reassign a ticket.");
        }
        ticket.assignTo(newAssigneeId, callerId.trim(), clock.instant());
        return ticketRepository.save(ticket);
    }

    public Ticket startWork(Long id, Long expectedVersion, String callerId, UserRole callerRole) {
        Ticket ticket = workTicket(id, expectedVersion, callerId, callerRole);
        ticket.startWork(callerId.trim(), clock.instant());
        return ticketRepository.save(ticket);
    }

    public Ticket hold(Long id, Long version, String callerId, UserRole role, String reason) {
        Ticket ticket = workTicket(id, version, callerId, role);
        ticket.hold(reason, callerId.trim(), clock.instant(), slaPolicy);
        return ticketRepository.save(ticket);
    }

    public Ticket resume(Long id, Long version, String callerId, UserRole role) {
        Ticket ticket = workTicket(id, version, callerId, role);
        ticket.resume(callerId.trim(), clock.instant(), slaPolicy);
        return ticketRepository.save(ticket);
    }

    public Ticket resolve(Long id, Long version, String callerId, UserRole role, String note) {
        Ticket ticket = workTicket(id, version, callerId, role);
        ticket.resolve(note, callerId.trim(), clock.instant());
        return ticketRepository.save(ticket);
    }

    public Ticket close(Long id, Long version, String callerId, UserRole role, String reason) {
        Ticket ticket = getTicket(id);
        boolean supervisor = role == UserRole.SUPERVISOR;
        if (callerId == null || callerId.isBlank() || (!supervisor && !isOwner(ticket, callerId, role))) {
            throw new UnauthorizedRoleException("Only the owner or a supervisor can close a ticket.");
        }
        requireVersion(version);
        requireCurrentVersion(ticket, version);
        ticket.close(callerId.trim(), supervisor, reason, clock.instant());
        return ticketRepository.save(ticket);
    }

    /**
     * Reopens a resolved ticket for its owner. The ticket checks the other conditions of DT-3.
     */
    public Ticket reopen(Long id, Long version, String callerId, UserRole role) {
        Ticket ticket = getTicket(id);
        if (!isOwner(ticket, callerId, role)) {
            throw new UnauthorizedRoleException("Only the owner can reopen a ticket.");
        }
        requireVersion(version);
        requireCurrentVersion(ticket, version);
        ticket.reopen(callerId.trim(), clock.instant(), calendar, slaPolicy);
        return ticketRepository.save(ticket);
    }

    private static boolean isOwner(Ticket ticket, String callerId, UserRole role) {
        return role == UserRole.REQUESTER && callerId != null
                && ticket.getRequesterId().equals(callerId.trim());
    }

    @Transactional(readOnly = true)
    public List<StatusChange> history(Long id) {
        return getTicket(id).getHistory();
    }

    private Ticket workTicket(Long id, Long expectedVersion, String callerId, UserRole callerRole) {
        Ticket ticket = getTicket(id);
        requireStaffIdentity(callerId, callerRole, "change work status");
        if (callerRole == UserRole.TECHNICIAN && !callerId.trim().equals(ticket.getAssigneeId())) {
            throw new UnauthorizedRoleException("Only the assignee or a supervisor can change work status.");
        }
        requireVersion(expectedVersion);
        requireCurrentVersion(ticket, expectedVersion);
        return ticket;
    }

    private static void requireStaffIdentity(String callerId, UserRole callerRole, String action) {
        if (callerRole == null || !callerRole.canManageTickets()) {
            throw new UnauthorizedRoleException("Only technicians or supervisors can " + action + ".");
        }
        if (callerId == null || callerId.isBlank()) {
            throw new UnauthorizedRoleException("The user ID of the caller is required to " + action + ".");
        }
    }

    private static void requireVersion(Long expectedVersion) {
        if (expectedVersion == null) {
            throw new InvalidTicketException("Ticket version is required.");
        }
    }

    private static void requireCurrentVersion(Ticket ticket, long expectedVersion) {
        if (expectedVersion != ticket.getVersion()) {
            throw new TicketConflictException(TicketConflictException.CHANGED_BY_ANOTHER_USER);
        }
    }

    @Transactional(readOnly = true)
    public Ticket getTicket(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
        ticket.addMissingFirstResponseDeadline(slaPolicy);
        return ticket;
    }

    /**
     * Returns the SLA state of the ticket at this moment, or null when it has no deadline yet.
     */
    public SlaState slaStateOf(Ticket ticket) {
        return slaPolicy.stateOf(ticket, clock.instant());
    }

    /**
     * Returns whether the first response is late at this moment, or null when this is not known.
     */
    public Boolean isFirstResponseLate(Ticket ticket) {
        return ticket.isFirstResponseLate(clock.instant());
    }

    @Transactional(readOnly = true)
    public List<Ticket> listTickets() {
        List<Ticket> tickets = ticketRepository.findAll();
        tickets.forEach(ticket -> ticket.addMissingFirstResponseDeadline(slaPolicy));
        return tickets;
    }
}
