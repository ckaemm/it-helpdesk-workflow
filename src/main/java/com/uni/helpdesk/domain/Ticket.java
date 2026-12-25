package com.uni.helpdesk.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Core domain entity representing an IT help desk service request.
 */
@Entity
@Table(name = "tickets")
public class Ticket {

    public static final int MAX_TITLE_LENGTH = 200;
    public static final int MAX_DESCRIPTION_LENGTH = 2000;
    public static final int MAX_REQUESTER_ID_LENGTH = 100;
    public static final int MAX_ASSIGNEE_ID_LENGTH = 100;
    public static final int MAX_REOPENINGS = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAX_TITLE_LENGTH)
    private String title;

    @Column(nullable = false, length = MAX_DESCRIPTION_LENGTH)
    private String description;

    @Column(nullable = false, length = MAX_REQUESTER_ID_LENGTH)
    private String requesterId;

    @Column(length = MAX_ASSIGNEE_ID_LENGTH)
    private String assigneeId;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private TicketCategory category;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private TicketPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    private Instant firstClassifiedAt;

    private Instant resolutionDeadline;

    private Instant firstResponseDeadline;

    private Instant firstResponseAt;

    private Instant resolvedAt;
    private Instant onHoldSince;
    private Instant segmentStart;
    private Duration pausedTime;

    @Enumerated(EnumType.STRING)
    private SlaState frozenState;

    @Column(length = 2000)
    private String resolutionNote;

    @Column(nullable = false, columnDefinition = "integer default 0")
    private int reopenCount;

    private Instant reopenedAt;

    private Instant escalatedAt;

    @ElementCollection
    @CollectionTable(name = "ticket_history", joinColumns = @JoinColumn(name = "ticket_id"))
    @OrderColumn(name = "sequence_number")
    private List<StatusChange> history = new ArrayList<>();

    @Version
    @Column(nullable = false, columnDefinition = "bigint default 0")
    private long version;

    protected Ticket() {
    }

    private Ticket(
            String title,
            String description,
            String requesterId,
            TicketStatus status,
            Instant createdAt,
            Instant updatedAt) {
        this.title = title;
        this.description = description;
        this.requesterId = requesterId;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Creates a new ticket in {@link TicketStatus#NEW} after enforcing creation invariants.
     */
    public static Ticket create(String title, String description, String requesterId, Instant now) {
        if (now == null) {
            throw new InvalidTicketException("Creation timestamp must not be null.");
        }
        return new Ticket(
                requireValidField(title, "title", MAX_TITLE_LENGTH),
                requireValidField(description, "description", MAX_DESCRIPTION_LENGTH),
                requireValidField(requesterId, "requesterId", MAX_REQUESTER_ID_LENGTH),
                TicketStatus.NEW,
                now,
                now);
    }

    private static String requireValidField(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new InvalidTicketException("Ticket " + fieldName + " must not be blank.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new InvalidTicketException(
                    "Ticket " + fieldName + " must not exceed " + maxLength + " characters.");
        }
        return trimmed;
    }

    /**
     * Classifies the ticket with category and priority unless it is already closed, and sets its deadline.
     */
    public void classify(TicketCategory category, TicketPriority priority, Instant now, SlaPolicy slaPolicy) {
        if (this.status == TicketStatus.CLOSED) {
            throw new TicketConflictException("Closed tickets cannot be reclassified.");
        }
        if (category == null) {
            throw new InvalidTicketException("Ticket category is required.");
        }
        if (priority == null) {
            throw new InvalidTicketException("Ticket priority is required.");
        }
        if (now == null) {
            throw new InvalidTicketException("Update timestamp must not be null.");
        }
        if (status == TicketStatus.ON_HOLD && this.priority != priority) {
            creditSegment(now, slaPolicy);
        }
        this.resolutionDeadline = slaPolicy.deadlineAfterClassification(this, priority, now);
        // After the first assignment a new priority does not change the result (TD-10).
        if (firstResponseAt == null || firstResponseDeadline == null) {
            this.firstResponseDeadline = slaPolicy.firstResponseDeadline(priority, createdAt);
        }
        if (firstClassifiedAt == null) {
            this.firstClassifiedAt = now;
        }
        this.category = category;
        this.priority = priority;
        this.updatedAt = now;
    }

    /**
     * Returns the trimmed technician ID, or rejects it when it is blank or too long.
     */
    public static String requireValidAssigneeId(String technicianId) {
        return requireValidField(technicianId, "technicianId", MAX_ASSIGNEE_ID_LENGTH);
    }

    /**
     * Sets the single assignee. Only the first assignment changes the status.
     */
    public void assignTo(String technicianId, String actor, Instant now) {
        if (isFinished()) {
            throw new TicketConflictException("Resolved or closed tickets cannot be assigned.");
        }
        this.assigneeId = technicianId;
        if (status == TicketStatus.NEW) {
            this.firstResponseAt = now;
            transition(TicketStatus.ASSIGNED, actor, now, null);
        } else {
            this.updatedAt = now;
        }
    }

    public void startWork(String actor, Instant now) {
        if (status != TicketStatus.ASSIGNED && status != TicketStatus.REOPENED) {
            throw new TicketConflictException("Work requires an assigned or reopened ticket.");
        }
        if (category == null || priority == null) {
            throw new TicketConflictException("Classify the ticket before starting work.");
        }
        transition(TicketStatus.IN_PROGRESS, actor, now, null);
    }

    public void hold(String reason, String actor, Instant now, SlaPolicy policy) {
        if (status != TicketStatus.IN_PROGRESS) {
            throw new TicketConflictException("Only work in progress can be put on hold.");
        }
        String explanation = requireReason(reason);
        frozenState = policy.stateOf(this, now);
        onHoldSince = now;
        segmentStart = now;
        transition(TicketStatus.ON_HOLD, actor, now, explanation);
    }

    public void resume(String actor, Instant now, SlaPolicy policy) {
        if (status != TicketStatus.ON_HOLD) {
            throw new TicketConflictException("Only work on hold can be resumed.");
        }
        creditSegment(now, policy);
        onHoldSince = null;
        segmentStart = null;
        frozenState = null;
        transition(TicketStatus.IN_PROGRESS, actor, now, null);
    }

    // Settle the old priority before CH-007 recalculates the deadline.
    // Only the remaining segment is still owed when work resumes.
    private void creditSegment(Instant now, SlaPolicy policy) {
        Duration credit = policy.countedTime(priority, segmentStart, now);
        pausedTime = getPausedTime().plus(credit);
        if (frozenState != SlaState.BREACHED) {
            resolutionDeadline = policy.deadlineAfterHold(priority, resolutionDeadline, segmentStart, now, credit);
        }
        segmentStart = now;
    }

    public Instant getOnHoldSince() {
        return onHoldSince;
    }

    public Duration getPausedTime() {
        return pausedTime == null ? Duration.ZERO : pausedTime;
    }

    public SlaState getFrozenState() {
        return frozenState;
    }

    public void resolve(String note, String actor, Instant now) {
        if (status != TicketStatus.IN_PROGRESS && status != TicketStatus.REOPENED) {
            throw new TicketConflictException("Only active or reopened tickets can be resolved.");
        }
        String trimmed = requireValidField(note, "resolutionNote", 2000);
        if (trimmed.length() < 15) {
            throw new InvalidTicketException("Resolution note must contain at least 15 characters.");
        }
        resolutionNote = trimmed;
        resolvedAt = now;
        transition(TicketStatus.RESOLVED, actor, now, null);
    }

    public void close(String actor, boolean supervisor, String reason, Instant now) {
        if (status != TicketStatus.RESOLVED) {
            throw new TicketConflictException("Only resolved tickets can be closed.");
        }
        transition(TicketStatus.CLOSED, actor, now, supervisor ? requireReason(reason) : null);
    }

    /**
     * Returns a resolved ticket to its assignee. The end of the window itself is still accepted (DT-3).
     */
    public void reopen(String actor, Instant now, WorkingHoursCalendar calendar, SlaPolicy policy) {
        if (status != TicketStatus.RESOLVED) {
            throw new TicketConflictException("Only resolved tickets can be reopened.");
        }
        if (now.isAfter(calendar.reopeningCutoff(resolvedAt))) {
            throw new TicketConflictException("The time to reopen this ticket is over. Please open a new ticket.");
        }
        if (reopenCount >= MAX_REOPENINGS) {
            throw new TicketConflictException(
                    "This ticket was already reopened " + MAX_REOPENINGS + " times. Please open a new ticket.");
        }
        reopenCount++;
        reopenedAt = now;
        pausedTime = Duration.ZERO;
        escalatedAt = null;
        resolutionDeadline = policy.resolutionDeadline(priority, now);
        transition(TicketStatus.REOPENED, actor, now, null);
    }

    public int getReopenCount() {
        return reopenCount;
    }

    /**
     * Returns when the current resolution time started: the last reopening, or else the first classification.
     */
    Instant getResolutionStart() {
        return reopenedAt == null ? firstClassifiedAt : reopenedAt;
    }

    private static String requireReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new InvalidTicketException("A reason is required.");
        }
        return reason.strip();
    }

    private void transition(TicketStatus next, String actor, Instant now, String reason) {
        history.add(new StatusChange(status, next, actor, now, reason));
        status = next;
        updatedAt = now;
    }

    public List<StatusChange> getHistory() {
        return List.copyOf(history);
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void closeIfExpired(Instant now, WorkingHoursCalendar calendar) {
        if (status == TicketStatus.RESOLVED && now.isAfter(calendar.reopeningCutoff(resolvedAt))) {
            transition(TicketStatus.CLOSED, "SYSTEM", now, null);
        }
    }

    /**
     * Saves the time of the escalation once, when the deadline has passed (REQ-16).
     */
    public void escalateIfOverdue(Instant now, SlaPolicy policy) {
        boolean urgent = priority == TicketPriority.HIGH || priority == TicketPriority.CRITICAL;
        if (escalatedAt == null && urgent && !isFinished() && policy.stateOf(this, now) == SlaState.BREACHED) {
            escalatedAt = now;
        }
    }

    public Instant getEscalatedAt() {
        return escalatedAt;
    }

    public boolean isFinished() {
        return status == TicketStatus.RESOLVED || status == TicketStatus.CLOSED;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getRequesterId() {
        return requesterId;
    }

    public String getAssigneeId() {
        return assigneeId;
    }

    public TicketCategory getCategory() {
        return category;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getFirstClassifiedAt() {
        return firstClassifiedAt;
    }

    public Instant getResolutionDeadline() {
        return resolutionDeadline;
    }

    public Instant getFirstResponseAt() {
        return firstResponseAt;
    }

    /**
     * Returns whether the first assignment was or is late, or null when this is not known.
     * It is not known without a priority, and for old tickets that were assigned before the time was recorded.
     */
    public Boolean isFirstResponseLate(Instant now) {
        boolean responseNotRecorded = firstResponseAt == null && status != TicketStatus.NEW;
        if (firstResponseDeadline == null || responseNotRecorded) {
            return null;
        }
        return (firstResponseAt == null ? now : firstResponseAt).isAfter(firstResponseDeadline);
    }

    /**
     * Sets the deadline of a ticket that was classified before the deadline was recorded.
     * Tickets that are already assigned stay unknown, because their first response was not recorded.
     */
    public void addMissingFirstResponseDeadline(SlaPolicy slaPolicy) {
        if (firstResponseDeadline == null && status == TicketStatus.NEW && priority != null) {
            firstResponseDeadline = slaPolicy.firstResponseDeadline(priority, createdAt);
        }
    }

    public Instant getFirstResponseDeadline() {
        return firstResponseDeadline;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public long getVersion() {
        return version;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
