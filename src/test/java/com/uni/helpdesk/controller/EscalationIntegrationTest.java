package com.uni.helpdesk.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uni.helpdesk.domain.TicketCategory;
import com.uni.helpdesk.domain.TicketPriority;
import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.repository.TicketRepository;
import com.uni.helpdesk.service.EscalationJob;
import com.uni.helpdesk.service.TicketService;
import java.time.Clock;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * The escalation job saves the escalation, and the ticket and the dashboard show it (REQ-16).
 */
@SpringBootTest
@AutoConfigureMockMvc
class EscalationIntegrationTest {

    // Monday 2026-12-21 at 10:00 in Istanbul. A CRITICAL ticket is due at 14:00.
    private static final Instant START = Instant.parse("2026-12-21T07:00:00Z");
    private static final Instant DEADLINE = Instant.parse("2026-12-21T11:00:00Z");

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private TicketService service;
    @Autowired private TicketRepository tickets;
    @Autowired private EscalationJob job;
    @MockBean private Clock clock;

    @BeforeEach
    void startWithoutTickets() {
        tickets.deleteAll();
        when(clock.instant()).thenReturn(START);
    }

    private long createTicket(TicketPriority priority) {
        long id = service.createTicket("Projector", "No picture", "owner").getId();
        service.classifyTicket(id, TicketCategory.HARDWARE, priority, 0L, UserRole.SUPERVISOR);
        return id;
    }

    private void runJobAt(Instant time) {
        when(clock.instant()).thenReturn(time);
        job.escalateOverdueTickets();
    }

    private JsonNode read(String path) throws Exception {
        return mapper.readTree(mvc.perform(get(path).header("X-User-Role", "SUPERVISOR"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    @Test
    void jobEscalatesOnlyTheOverdueUrgentTicketAndOnlyOnce() throws Exception {
        long critical = createTicket(TicketPriority.CRITICAL);
        long high = createTicket(TicketPriority.HIGH);

        runJobAt(DEADLINE.minusSeconds(1));
        assertThat(read("/api/tickets/" + critical).path("escalatedAt").isNull()).isTrue();

        runJobAt(DEADLINE);
        runJobAt(DEADLINE.plusSeconds(60));

        assertThat(read("/api/tickets/" + critical).path("escalatedAt").asText()).isEqualTo("2026-12-21T11:00:00Z");
        assertThat(read("/api/tickets/" + high).path("escalatedAt").isNull()).isTrue();
    }

    @Test
    void dashboardListShowsTheEscalation() throws Exception {
        createTicket(TicketPriority.CRITICAL);

        runJobAt(DEADLINE);

        JsonNode urgent = read("/api/dashboard/summary").path("urgentTickets");
        assertThat(urgent).hasSize(1);
        assertThat(urgent.get(0).path("escalatedAt").asText()).isEqualTo("2026-12-21T11:00:00Z");
    }
}
