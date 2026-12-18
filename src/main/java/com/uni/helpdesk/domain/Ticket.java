package com.uni.helpdesk.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;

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

    private Instant resolvedAt;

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
        this.resolutionDeadline = slaPolicy.deadlineAfterClassification(this, priority, now);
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
    public void assignTo(String technicianId, Instant now) {
        if (isFinished()) {
            throw new TicketConflictException("Resolved or closed tickets cannot be assigned.");
        }
        this.assigneeId = technicianId;
        if (status == TicketStatus.NEW) {
            this.status = TicketStatus.ASSIGNED;
        }
        this.updatedAt = now;
    }

    public void startWork(Instant now) {
        if (status != TicketStatus.ASSIGNED) {
            throw new TicketConflictException("Only an assigned ticket can start work.");
        }
        if (category == null || priority == null) {
            throw new TicketConflictException("Classify the ticket before starting work.");
        }
        this.status = TicketStatus.IN_PROGRESS;
        this.updatedAt = now;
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
