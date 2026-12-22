package com.uni.helpdesk.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.uni.helpdesk.domain.InvalidTicketException;
import com.uni.helpdesk.domain.SlaPolicy;
import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.TicketConflictException;
import com.uni.helpdesk.domain.TicketNotFoundException;
import com.uni.helpdesk.domain.TicketStatus;
import com.uni.helpdesk.domain.UnauthorizedRoleException;
import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.domain.WorkingHoursCalendar;
import com.uni.helpdesk.repository.TicketRepository;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Unit tests for REQ-02 ticket assignment: roles, single assignee, version and status rules.
 */
class TicketAssignmentTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-21T07:00:00Z");
    private static final Instant ASSIGNED_AT = Instant.parse("2026-12-21T07:10:00Z");
    private static final long VERSION = 3L;
    private static final String TECH_A = "tech-a";
    private static final String TECH_B = "tech-b";
    private static final String SUPERVISOR_ID = "sup-1";

    private Ticket ticket;
    private int saveCalls;
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        saveCalls = 0;
        ticket = Ticket.create(
                "Projector in B-104 does not turn on", "No light and no sound.", "staff-12", CREATED_AT);
        ReflectionTestUtils.setField(ticket, "version", VERSION);

        TicketRepository stubRepository = (TicketRepository) Proxy.newProxyInstance(
                TicketRepository.class.getClassLoader(),
                new Class<?>[] {TicketRepository.class},
                (proxy, method, args) -> {
                    if ("findById".equals(method.getName())) {
                        return Long.valueOf(1L).equals(args[0]) ? Optional.of(ticket) : Optional.empty();
                    }
                    if ("save".equals(method.getName())) {
                        saveCalls++;
                        return args[0];
                    }
                    throw new UnsupportedOperationException("Unexpected repository call: " + method.getName());
                });
        ticketService = new TicketService(
                stubRepository,
                Clock.fixed(ASSIGNED_AT, ZoneOffset.UTC),
                new SlaPolicy(new WorkingHoursCalendar()),
                new WorkingHoursCalendar());
    }

    @Test
    void technicianTakesNewTicket() {
        Ticket updated = ticketService.assignTicket(1L, TECH_A, VERSION, TECH_A, UserRole.TECHNICIAN);

        assertThat(updated.getAssigneeId()).isEqualTo(TECH_A);
        assertThat(updated.getStatus()).isEqualTo(TicketStatus.ASSIGNED);
        assertThat(updated.getUpdatedAt()).isEqualTo(ASSIGNED_AT);
        assertThat(updated.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(saveCalls).isEqualTo(1);
    }

    @Test
    void supervisorAssignsNewTicketToAnyTechnician() {
        Ticket updated = ticketService.assignTicket(1L, TECH_B, VERSION, SUPERVISOR_ID, UserRole.SUPERVISOR);

        assertThat(updated.getAssigneeId()).isEqualTo(TECH_B);
        assertThat(updated.getStatus()).isEqualTo(TicketStatus.ASSIGNED);
        assertThat(saveCalls).isEqualTo(1);
    }

    @ParameterizedTest
    @EnumSource(value = TicketStatus.class, names = {"ASSIGNED", "IN_PROGRESS", "ON_HOLD", "REOPENED"})
    void supervisorReassignsWithoutChangingStatus(TicketStatus status) {
        givenTicketAssignedTo(TECH_A, status);

        Ticket updated = ticketService.assignTicket(1L, TECH_B, VERSION, SUPERVISOR_ID, UserRole.SUPERVISOR);

        assertThat(updated.getAssigneeId()).isEqualTo(TECH_B);
        assertThat(updated.getStatus()).isEqualTo(status);
        assertThat(updated.getUpdatedAt()).isEqualTo(ASSIGNED_AT);
        assertThat(saveCalls).isEqualTo(1);
    }

    @Test
    void rejectsTechnicianAssigningToSomebodyElse() {
        assertThatThrownBy(() -> ticketService.assignTicket(1L, TECH_B, VERSION, TECH_A, UserRole.TECHNICIAN))
                .isInstanceOf(UnauthorizedRoleException.class);

        assertTicketUnchanged(null, TicketStatus.NEW);
    }

    @Test
    void rejectsTechnicianTakingAssignedTicketWithCurrentVersion() {
        givenTicketAssignedTo(TECH_A, TicketStatus.ASSIGNED);

        assertThatThrownBy(() -> ticketService.assignTicket(1L, TECH_B, VERSION, TECH_B, UserRole.TECHNICIAN))
                .isInstanceOf(UnauthorizedRoleException.class);

        assertTicketUnchanged(TECH_A, TicketStatus.ASSIGNED);
    }

    @Test
    void rejectsTechnicianTakingTicketWithOldVersion() {
        givenTicketAssignedTo(TECH_A, TicketStatus.ASSIGNED);

        assertThatThrownBy(() -> ticketService.assignTicket(1L, TECH_B, VERSION - 1, TECH_B, UserRole.TECHNICIAN))
                .isInstanceOf(TicketConflictException.class);

        assertTicketUnchanged(TECH_A, TicketStatus.ASSIGNED);
    }

    @ParameterizedTest
    @NullSource
    @EnumSource(value = UserRole.class, names = "REQUESTER")
    void rejectsRequesterOrMissingRole(UserRole role) {
        assertThatThrownBy(() -> ticketService.assignTicket(1L, TECH_A, VERSION, TECH_A, role))
                .isInstanceOf(UnauthorizedRoleException.class);

        assertTicketUnchanged(null, TicketStatus.NEW);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void rejectsMissingCallerId(String callerId) {
        assertThatThrownBy(() -> ticketService.assignTicket(1L, TECH_A, VERSION, callerId, UserRole.SUPERVISOR))
                .isInstanceOf(UnauthorizedRoleException.class);

        assertTicketUnchanged(null, TicketStatus.NEW);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void rejectsBlankTechnicianId(String technicianId) {
        assertThatThrownBy(() -> ticketService.assignTicket(
                1L, technicianId, VERSION, SUPERVISOR_ID, UserRole.SUPERVISOR))
                .isInstanceOf(InvalidTicketException.class);

        assertTicketUnchanged(null, TicketStatus.NEW);
    }

    @Test
    void acceptsTechnicianIdWithMaximumLength() {
        String longestId = "t".repeat(100);

        Ticket updated = ticketService.assignTicket(1L, longestId, VERSION, SUPERVISOR_ID, UserRole.SUPERVISOR);

        assertThat(updated.getAssigneeId()).isEqualTo(longestId);
    }

    @Test
    void rejectsTechnicianIdExceedingMaximumLength() {
        assertThatThrownBy(() -> ticketService.assignTicket(
                1L, "t".repeat(101), VERSION, SUPERVISOR_ID, UserRole.SUPERVISOR))
                .isInstanceOf(InvalidTicketException.class);

        assertTicketUnchanged(null, TicketStatus.NEW);
    }

    @Test
    void rejectsMissingVersion() {
        assertThatThrownBy(() -> ticketService.assignTicket(1L, TECH_A, null, TECH_A, UserRole.TECHNICIAN))
                .isInstanceOf(InvalidTicketException.class);

        assertTicketUnchanged(null, TicketStatus.NEW);
    }

    @ParameterizedTest
    @EnumSource(value = TicketStatus.class, names = {"RESOLVED", "CLOSED"})
    void rejectsAssigningFinishedTicket(TicketStatus status) {
        givenTicketAssignedTo(TECH_A, status);

        assertThatThrownBy(() -> ticketService.assignTicket(
                1L, TECH_B, VERSION, SUPERVISOR_ID, UserRole.SUPERVISOR))
                .isInstanceOf(TicketConflictException.class);

        assertTicketUnchanged(TECH_A, status);
    }

    @Test
    void rejectsUnknownTicketId() {
        assertThatThrownBy(() -> ticketService.assignTicket(99L, TECH_A, VERSION, TECH_A, UserRole.TECHNICIAN))
                .isInstanceOf(TicketNotFoundException.class);
    }

    private void givenTicketAssignedTo(String assigneeId, TicketStatus status) {
        // The other status transitions are implemented later in #8.
        ReflectionTestUtils.setField(ticket, "assigneeId", assigneeId);
        ReflectionTestUtils.setField(ticket, "status", status);
    }

    private void assertTicketUnchanged(String assigneeId, TicketStatus status) {
        assertThat(ticket.getAssigneeId()).isEqualTo(assigneeId);
        assertThat(ticket.getStatus()).isEqualTo(status);
        assertThat(ticket.getUpdatedAt()).isEqualTo(CREATED_AT);
        assertThat(saveCalls).isZero();
    }
}
