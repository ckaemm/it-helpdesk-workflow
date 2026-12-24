package com.uni.helpdesk.controller;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.uni.helpdesk.service.TicketService;
import java.time.Clock;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Integration tests for REQ-03: the deadline is saved and the SLA state follows the clock.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TicketSlaIntegrationTest {

    // Friday 2026-12-18 at 16:30 in Istanbul. A HIGH ticket is due on Monday at 16:30.
    private static final Instant CLASSIFIED_AT = Instant.parse("2026-12-18T13:30:00Z");
    private static final Instant DEADLINE = Instant.parse("2026-12-21T13:30:00Z");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketService ticketService;

    @MockBean
    private Clock clock;

    private long ticketId;

    @BeforeEach
    void createTicket() {
        when(clock.instant()).thenReturn(CLASSIFIED_AT);
        ticketId = ticketService.createTicket("Projector fault", "No picture in B-104.", "staff-12").getId();
    }

    @Test
    void savesDeadlineAndShowsBreachWhenTheClockReachesIt() throws Exception {
        classify("HIGH")
                .andExpect(jsonPath("$.resolutionDeadline").value(DEADLINE.toString()))
                .andExpect(jsonPath("$.slaState").value("ON_TRACK"));

        when(clock.instant()).thenReturn(DEADLINE);

        mockMvc.perform(get("/api/tickets/{id}", ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resolutionDeadline").value(DEADLINE.toString()))
                .andExpect(jsonPath("$.slaState").value("BREACHED"));
    }

    @Test
    void keepsSavedDeadlineWhenRaisedPriorityIsLoweredAgain() throws Exception {
        // Monday 08:30 LOW, Wednesday 10:00 HIGH and Wednesday 11:00 MEDIUM in Istanbul.
        when(clock.instant()).thenReturn(Instant.parse("2026-12-21T05:30:00Z"));
        classify("LOW").andExpect(jsonPath("$.resolutionDeadline").value("2026-12-25T14:30:00Z"));

        when(clock.instant()).thenReturn(Instant.parse("2026-12-23T07:00:00Z"));
        classify("HIGH").andExpect(jsonPath("$.resolutionDeadline").value("2026-12-24T07:00:00Z"));

        when(clock.instant()).thenReturn(Instant.parse("2026-12-23T08:00:00Z"));
        classify("MEDIUM");

        mockMvc.perform(get("/api/tickets/{id}", ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority").value("MEDIUM"))
                .andExpect(jsonPath("$.resolutionDeadline").value("2026-12-24T07:00:00Z"))
                .andExpect(jsonPath("$.slaState").value("ON_TRACK"));
    }

    @Test
    void showsNoDeadlineBeforeClassification() throws Exception {
        mockMvc.perform(get("/api/tickets/{id}", ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resolutionDeadline").value(nullValue()))
                .andExpect(jsonPath("$.slaState").value(nullValue()));
    }

    private ResultActions classify(String priority) throws Exception {
        return mockMvc.perform(patch("/api/tickets/{id}/classify", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"category": "HARDWARE", "priority": "%s", "version": %d}
                                """.formatted(priority, ticketService.getTicket(ticketId).getVersion()))
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isOk());
    }
}
