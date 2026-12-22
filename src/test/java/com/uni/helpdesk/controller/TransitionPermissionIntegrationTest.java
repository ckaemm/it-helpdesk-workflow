package com.uni.helpdesk.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

import com.uni.helpdesk.domain.TicketCategory;
import com.uni.helpdesk.domain.TicketPriority;
import com.uni.helpdesk.domain.TicketStatus;
import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.service.TicketService;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/**
 * NFR-04: tries every action in every status with every kind of caller (SRS, DT-1).
 * Reopening (T8) is added with #9. The system closes tickets without a request (T7), so it is not here.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TransitionPermissionIntegrationTest {

    private static final Instant NOW = Instant.parse("2026-12-21T07:00:00Z");
    private static final String NOTE = "Lamp replaced and tested";

    private enum Action { ASSIGN, START, HOLD, RESUME, RESOLVE, CLOSE }

    private enum Caller {
        OWNER("staff-12", "REQUESTER"),
        OTHER_REQUESTER("staff-99", "REQUESTER"),
        ASSIGNEE("tech-a", "TECHNICIAN"),
        OTHER_TECHNICIAN("tech-b", "TECHNICIAN"),
        SUPERVISOR("boss", "SUPERVISOR"),
        NO_ROLE("tech-a", null);

        private final String id;
        private final String role;

        Caller(String id, String role) {
            this.id = id;
            this.role = role;
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketService service;

    @Autowired
    private JdbcTemplate db;

    @MockBean
    private Clock clock;

    @BeforeEach
    void setClock() {
        when(clock.instant()).thenReturn(NOW);
    }

    @ParameterizedTest
    @EnumSource(Action.class)
    @DisplayName("Only the callers of DT-1 can do an action, and a rejected action changes nothing")
    void followsDecisionTable(Action action) throws Exception {
        List<String> mistakes = new ArrayList<>();
        for (TicketStatus status : TicketStatus.values()) {
            for (Caller caller : Caller.values()) {
                long id = ticketIn(status);
                String before = read(id);

                int result = send(action, id, caller);

                int expected = expected(action, status, caller);
                String name = action + " in " + status + " by " + caller;
                if (result != expected) {
                    mistakes.add(name + ": expected " + expected + " but was " + result);
                }
                if (expected != 200 && !read(id).equals(before)) {
                    mistakes.add(name + ": the ticket was changed");
                }
            }
        }
        assertThat(mistakes).isEmpty();
    }

    /** The rules of DT-1, written here again and not taken from the application code. */
    private static int expected(Action action, TicketStatus status, Caller caller) {
        boolean allowedCaller = switch (action) {
            // A new ticket has no assignee, so every technician can take it. Later only a supervisor reassigns.
            case ASSIGN -> caller == Caller.SUPERVISOR || (status == TicketStatus.NEW
                    && (caller == Caller.ASSIGNEE || caller == Caller.OTHER_TECHNICIAN));
            case CLOSE -> caller == Caller.SUPERVISOR || caller == Caller.OWNER;
            default -> caller == Caller.SUPERVISOR
                    || (caller == Caller.ASSIGNEE && status != TicketStatus.NEW);
        };
        if (!allowedCaller) {
            return 403;
        }
        boolean allowedStatus = switch (action) {
            case ASSIGN -> status != TicketStatus.RESOLVED && status != TicketStatus.CLOSED;
            case START -> status == TicketStatus.ASSIGNED || status == TicketStatus.REOPENED;
            case HOLD -> status == TicketStatus.IN_PROGRESS;
            case RESUME -> status == TicketStatus.ON_HOLD;
            case RESOLVE -> status == TicketStatus.IN_PROGRESS || status == TicketStatus.REOPENED;
            case CLOSE -> status == TicketStatus.RESOLVED;
        };
        return allowedStatus ? 200 : 409;
    }

    private long ticketIn(TicketStatus status) {
        long id = service.createTicket("Projector fault", "No picture in B-104.", "staff-12").getId();
        service.classifyTicket(id, TicketCategory.HARDWARE, TicketPriority.HIGH, UserRole.SUPERVISOR);
        if (status == TicketStatus.NEW) {
            return id;
        }
        service.assignTicket(id, "tech-a", version(id), "boss", UserRole.SUPERVISOR);
        if (status == TicketStatus.ASSIGNED) {
            return id;
        }
        service.startWork(id, version(id), "tech-a", UserRole.TECHNICIAN);
        if (status == TicketStatus.ON_HOLD) {
            service.hold(id, version(id), "tech-a", UserRole.TECHNICIAN, "Waiting for parts");
        } else if (status != TicketStatus.IN_PROGRESS) {
            service.resolve(id, version(id), "tech-a", UserRole.TECHNICIAN, NOTE);
        }
        if (status == TicketStatus.CLOSED) {
            service.close(id, version(id), "staff-12", UserRole.REQUESTER, null);
        } else if (status == TicketStatus.REOPENED) {
            // Reopening does not exist before #9.
            db.update("update tickets set status = 'REOPENED' where id = ?", id);
        }
        assertThat(service.getTicket(id).getStatus()).isEqualTo(status);
        return id;
    }

    private long version(long id) {
        return service.getTicket(id).getVersion();
    }

    // The body is always valid, so only the caller or the status can be the reason for a rejection.
    private int send(Action action, long id, Caller caller) throws Exception {
        String technician = caller == Caller.SUPERVISOR ? "tech-b" : caller.id;
        var request = patch("/api/tickets/{id}/" + action.name().toLowerCase(Locale.ROOT), id)
                .header("X-User-Id", caller.id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"version": %d, "technicianId": "%s", "reason": "Needed for the test", "resolutionNote": "%s"}
                        """.formatted(version(id), technician, NOTE));
        if (caller.role != null) {
            request.header("X-User-Role", caller.role);
        }
        return mockMvc.perform(request).andReturn().getResponse().getStatus();
    }

    private String read(long id) throws Exception {
        return mockMvc.perform(get("/api/tickets/{id}", id)).andReturn().getResponse().getContentAsString()
                + mockMvc.perform(get("/api/tickets/{id}/history", id)).andReturn().getResponse().getContentAsString();
    }
}
