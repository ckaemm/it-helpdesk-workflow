package com.uni.helpdesk.domain;

/**
 * Actor roles used to authorize help desk operations.
 */
public enum UserRole {
    REQUESTER,
    TECHNICIAN,
    SUPERVISOR;

    public boolean canManageTickets() {
        return this == TECHNICIAN || this == SUPERVISOR;
    }
}
