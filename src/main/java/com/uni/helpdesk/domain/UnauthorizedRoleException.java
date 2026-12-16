package com.uni.helpdesk.domain;

/**
 * Thrown when a caller attempts an operation not permitted for their role.
 */
public class UnauthorizedRoleException extends RuntimeException {

    public UnauthorizedRoleException(String message) {
        super(message);
    }
}
