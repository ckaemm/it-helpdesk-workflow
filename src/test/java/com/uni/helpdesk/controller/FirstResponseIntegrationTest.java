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
        service.classifyTicket(id, TicketCategory.HARDWARE, TicketPriority.HIGH, UserRole.SUPERVISOR);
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

    private long version() {
        return service.getTicket(id).getVersion();
    }
}
