package com.uni.helpdesk.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uni.helpdesk.domain.TicketCategory;
import com.uni.helpdesk.domain.TicketPriority;
import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.service.TicketService;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/**
 * First response time and deadline in the ticket response (REQ-08).
 */
@SpringBootTest
@AutoConfigureMockMvc
class FirstResponseIntegrationTest {

    // Monday 2026-12-21 at 10:00 in Istanbul.
    private static final Instant CREATED = Instant.parse("2026-12-21T07:00:00Z");

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private TicketService service;
    @Autowired private JdbcTemplate jdbc;
    @MockBean private Clock clock;
    private long id;

    @BeforeEach
    void createTicket() {
        when(clock.instant()).thenReturn(CREATED);
        id = service.createTicket("Projector", "No picture", "owner").getId();
    }

    private JsonNode read() throws Exception {
        return mapper.readTree(mvc.perform(get("/api/tickets/{id}", id))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    @Test
    void newTicketHasNoFirstResponseData() throws Exception {
        var ticket = read();

        for (String field : new String[] {"firstResponseDeadline", "firstResponseAt", "firstResponseLate"}) {
            assertThat(ticket.has(field)).as(field).isTrue();
            assertThat(ticket.path(field).isNull()).as(field).isTrue();
        }
    }

    @Test
    void savedResultStaysLateAfterAReassignment() throws Exception {
        service.classifyTicket(id, TicketCategory.HARDWARE, TicketPriority.HIGH, version(), UserRole.SUPERVISOR);
        assertThat(read().path("firstResponseDeadline").asText()).isEqualTo("2026-12-21T08:00:00Z");
        assertThat(read().path("firstResponseLate").asText()).isEqualTo("false");

        when(clock.instant()).thenReturn(CREATED.plusSeconds(3601));
        assertThat(read().path("firstResponseLate").asText()).isEqualTo("true");
        service.assignTicket(id, "tech", version(), "tech", UserRole.TECHNICIAN);
        when(clock.instant()).thenReturn(CREATED.plusSeconds(7200));
        service.assignTicket(id, "other", version(), "boss", UserRole.SUPERVISOR);

        assertThat(read().path("assigneeId").asText()).isEqualTo("other");
        assertThat(read().path("firstResponseAt").asText()).isEqualTo("2026-12-21T08:00:01Z");
        assertThat(read().path("firstResponseLate").asText()).isEqualTo("true");
    }

    @Test
    void ticketClassifiedBeforeTheUpgradeGetsItsDeadline() throws Exception {
        service.classifyTicket(id, TicketCategory.NETWORK, TicketPriority.CRITICAL, version(), UserRole.SUPERVISOR);
        clearFirstResponseColumns();
        long versionBefore = version();

        assertFirstResponse(read(), "2026-12-21T07:15:00Z", null, "false");
        assertThat(version()).isEqualTo(versionBefore);

        when(clock.instant()).thenReturn(CREATED.plusSeconds(600));
        assertFirstResponse(assign("tech"), "2026-12-21T07:15:00Z", "2026-12-21T07:10:00Z", "false");
        when(clock.instant()).thenReturn(CREATED.plusSeconds(7200));
        assertFirstResponse(read(), "2026-12-21T07:15:00Z", "2026-12-21T07:10:00Z", "false");
    }

    @Test
    void ticketListShowsTheDeadlineOfATicketClassifiedBeforeTheUpgrade() throws Exception {
        service.classifyTicket(id, TicketCategory.NETWORK, TicketPriority.CRITICAL, version(), UserRole.SUPERVISOR);
        clearFirstResponseColumns();

        JsonNode tickets = mapper.readTree(mvc.perform(get("/api/tickets"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());

        for (JsonNode ticket : tickets) {
            if (ticket.path("id").asLong() == id) {
                assertFirstResponse(ticket, "2026-12-21T07:15:00Z", null, "false");
                return;
            }
        }
        throw new AssertionError("The ticket is not in the list.");
    }

    @Test
    void ticketAssignedBeforeTheUpgradeKeepsAnUnknownResult() throws Exception {
        service.classifyTicket(id, TicketCategory.NETWORK, TicketPriority.CRITICAL, version(), UserRole.SUPERVISOR);
        service.assignTicket(id, "tech", version(), "tech", UserRole.TECHNICIAN);
        clearFirstResponseColumns();

        assertFirstResponse(read(), null, null, null);
        assertFirstResponse(assign("other"), null, null, null);
        assertFirstResponse(read(), null, null, null);
    }

    // Version 0.1.0 did not have these columns, so they are empty after an upgrade.
    private void clearFirstResponseColumns() {
        assertThat(jdbc.update("update tickets set first_response_deadline = null, first_response_at = null"
                + " where id = ?", id)).isEqualTo(1);
    }

    private JsonNode assign(String technicianId) throws Exception {
        String body = mapper.writeValueAsString(Map.of("technicianId", technicianId, "version", version()));
        return mapper.readTree(mvc.perform(patch("/api/tickets/{id}/assign", id)
                        .header("X-User-Id", "boss").header("X-User-Role", "SUPERVISOR")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    private static void assertFirstResponse(JsonNode ticket, String deadline, String at, String late) {
        assertThat(ticket.path("firstResponseDeadline").asText(null)).as("deadline").isEqualTo(deadline);
        assertThat(ticket.path("firstResponseAt").asText(null)).as("first response").isEqualTo(at);
        assertThat(ticket.path("firstResponseLate").asText(null)).as("late").isEqualTo(late);
    }

    private long version() {
        return service.getTicket(id).getVersion();
    }
}
