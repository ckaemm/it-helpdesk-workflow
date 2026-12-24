package com.uni.helpdesk.controller;

import static org.hamcrest.Matchers.anEmptyMap;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.TicketCategory;
import com.uni.helpdesk.domain.TicketPriority;
import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.repository.TicketRepository;
import com.uni.helpdesk.service.TicketService;
import java.time.Clock;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Integration tests for REQ-07: the dashboard summary uses saved tickets, the clock and the caller role.
 */
@SpringBootTest
@AutoConfigureMockMvc
class DashboardIntegrationTest {

    private static final String SUMMARY = "/api/dashboard/summary";

    // Monday 2026-12-21 at 08:00 in Istanbul. A CRITICAL ticket is due at 12:00.
    private static final Instant START = Instant.parse("2026-12-21T05:00:00Z");
    private static final Instant DEADLINE = Instant.parse("2026-12-21T09:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TicketRepository ticketRepository;

    @MockBean
    private Clock clock;

    @BeforeEach
    void startWithoutTickets() {
        ticketRepository.deleteAll();
        when(clock.instant()).thenReturn(START);
    }

    @ParameterizedTest
    @ValueSource(strings = {"TECHNICIAN", "SUPERVISOR"})
    void showsZerosToStaffWhenThereAreNoTickets(String role) throws Exception {
        mockMvc.perform(get(SUMMARY).header("X-User-Role", role))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.byStatus.NEW").value(0))
                .andExpect(jsonPath("$.byPriority.UNCLASSIFIED").value(0))
                .andExpect(jsonPath("$.bySlaState.BREACHED").value(0))
                .andExpect(jsonPath("$.onHoldBySlaState.AT_RISK").value(0))
                .andExpect(jsonPath("$.urgentTickets", hasSize(0)))
                .andExpect(jsonPath("$.byTechnician", anEmptyMap()))
                .andExpect(jsonPath("$.unassigned").value(0));
    }

    @Test
    void showsSavedTicketsAndFollowsTheClock() throws Exception {
        long criticalId = createTicket("Projector fault").getId();
        ticketService.assignTicket(criticalId, "tech-a", 0L, "tech-a", UserRole.TECHNICIAN);
        ticketService.classifyTicket(
                criticalId, TicketCategory.HARDWARE, TicketPriority.CRITICAL, 1L, UserRole.TECHNICIAN);
        createTicket("Password reset");

        mockMvc.perform(get(SUMMARY).header("X-User-Role", "SUPERVISOR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.byStatus.ASSIGNED").value(1))
                .andExpect(jsonPath("$.byStatus.NEW").value(1))
                .andExpect(jsonPath("$.byPriority.CRITICAL").value(1))
                .andExpect(jsonPath("$.byPriority.UNCLASSIFIED").value(1))
                .andExpect(jsonPath("$.bySlaState.ON_TRACK").value(1))
                .andExpect(jsonPath("$.byTechnician['tech-a']").value(1))
                .andExpect(jsonPath("$.unassigned").value(1));

        when(clock.instant()).thenReturn(DEADLINE);

        mockMvc.perform(get(SUMMARY).header("X-User-Role", "SUPERVISOR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bySlaState.ON_TRACK").value(0))
                .andExpect(jsonPath("$.bySlaState.BREACHED").value(1))
                .andExpect(jsonPath("$.urgentTickets", hasSize(1)))
                .andExpect(jsonPath("$.urgentTickets[0].id").value(criticalId))
                .andExpect(jsonPath("$.urgentTickets[0].title").value("Projector fault"))
                .andExpect(jsonPath("$.urgentTickets[0].priority").value("CRITICAL"))
                .andExpect(jsonPath("$.urgentTickets[0].status").value("ASSIGNED"))
                .andExpect(jsonPath("$.urgentTickets[0].assigneeId").value("tech-a"))
                .andExpect(jsonPath("$.urgentTickets[0].resolutionDeadline").value(DEADLINE.toString()))
                .andExpect(jsonPath("$.urgentTickets[0].slaState").value("BREACHED"));
    }

    @Test
    void rejectsRequesterWithForbidden() throws Exception {
        mockMvc.perform(get(SUMMARY).header("X-User-Role", "REQUESTER"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsMissingRoleWithForbidden() throws Exception {
        mockMvc.perform(get(SUMMARY))
                .andExpect(status().isForbidden());
    }

    private Ticket createTicket(String title) {
        return ticketService.createTicket(title, "Please check room B-104.", "staff-12");
    }
}
