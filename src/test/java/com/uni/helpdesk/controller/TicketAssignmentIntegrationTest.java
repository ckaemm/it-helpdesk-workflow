package com.uni.helpdesk.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Integration tests for REQ-02 ticket assignment through the HTTP endpoint and the database.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TicketAssignmentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketService ticketService;

    private long ticketId;

    @BeforeEach
    void createTicket() {
        ticketId = ticketService.createTicket("Projector fault", "No picture in B-104.", "staff-12").getId();
    }

    @Test
    void technicianTakesTicketAndVersionIncreases() throws Exception {
        mockMvc.perform(get("/api/tickets/{id}", ticketId))
                .andExpect(jsonPath("$.version").value(0));

        mockMvc.perform(assignRequest(ticketId, "tech-a", 0)
                        .header("X-User-Id", "tech-a")
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assigneeId").value("tech-a"))
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(get("/api/tickets/{id}", ticketId))
                .andExpect(jsonPath("$.assigneeId").value("tech-a"))
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void rejectsMissingUserIdWithForbidden() throws Exception {
        mockMvc.perform(assignRequest(ticketId, "tech-a", 0).header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    void rejectsMissingRoleWithForbidden() throws Exception {
        mockMvc.perform(assignRequest(ticketId, "tech-a", 0).header("X-User-Id", "tech-a"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    void rejectsTakingAssignedTicketWithCurrentVersionWithForbidden() throws Exception {
        long currentVersion = assignToTechnicianA();

        mockMvc.perform(assignRequest(ticketId, "tech-b", currentVersion)
                        .header("X-User-Id", "tech-b")
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    void rejectsOldVersionWithConflict() throws Exception {
        assignToTechnicianA();

        mockMvc.perform(assignRequest(ticketId, "tech-b", 0)
                        .header("X-User-Id", "tech-b")
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("TICKET_CONFLICT"));
    }

    @Test
    void rejectsMissingVersionWithBadRequest() throws Exception {
        mockMvc.perform(patch("/api/tickets/{id}/assign", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"technicianId": "tech-a"}
                                """)
                        .header("X-User-Id", "tech-a")
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_TICKET"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.9", "1.5"})
    void rejectsFractionalVersionWithoutChangingTicket(String version) throws Exception {
        String before = readTicket();

        mockMvc.perform(patch("/api/tickets/{id}/assign", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"technicianId": "tech-a", "version": %s}
                                """.formatted(version))
                        .header("X-User-Id", "tech-a")
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));

        // The whole ticket is compared: status, assignee, version and updatedAt stay the same.
        assertThat(readTicket()).isEqualTo(before);
    }

    @Test
    void returnsNotFoundForUnknownTicket() throws Exception {
        mockMvc.perform(assignRequest(999999L, "tech-a", 0)
                        .header("X-User-Id", "tech-a")
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("TICKET_NOT_FOUND"));
    }

    private String readTicket() throws Exception {
        return mockMvc.perform(get("/api/tickets/{id}", ticketId))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private long assignToTechnicianA() {
        ticketService.assignTicket(ticketId, "tech-a", 0L, "tech-a", UserRole.TECHNICIAN);
        return ticketService.getTicket(ticketId).getVersion();
    }

    private static MockHttpServletRequestBuilder assignRequest(long id, String technicianId, long version) {
        return patch("/api/tickets/{id}/assign", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"technicianId": "%s", "version": %d}
                        """.formatted(technicianId, version));
    }
}
