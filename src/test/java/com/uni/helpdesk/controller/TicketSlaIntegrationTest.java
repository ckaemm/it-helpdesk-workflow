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
        mockMvc.perform(patch("/api/tickets/{id}/classify", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"category": "HARDWARE", "priority": "HIGH"}
                                """)
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resolutionDeadline").value(DEADLINE.toString()))
                .andExpect(jsonPath("$.slaState").value("ON_TRACK"));

        when(clock.instant()).thenReturn(DEADLINE);

        mockMvc.perform(get("/api/tickets/{id}", ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resolutionDeadline").value(DEADLINE.toString()))
                .andExpect(jsonPath("$.slaState").value("BREACHED"));
    }

    @Test
    void showsNoDeadlineBeforeClassification() throws Exception {
        mockMvc.perform(get("/api/tickets/{id}", ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resolutionDeadline").value(nullValue()))
                .andExpect(jsonPath("$.slaState").value(nullValue()));
    }
}
