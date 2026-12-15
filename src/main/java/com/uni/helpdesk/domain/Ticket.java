package com.uni.helpdesk.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Core domain entity representing an IT help desk service request.
 */
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false, length = 100)
    private String requesterId;

    @Column(length = 100)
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
                requireNonBlank(title, "title"),
                requireNonBlank(description, "description"),
                requireNonBlank(requesterId, "requesterId"),
                TicketStatus.NEW,
                now,
                now);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidTicketException("Ticket " + fieldName + " must not be blank.");
        }
        return value.trim();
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

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
