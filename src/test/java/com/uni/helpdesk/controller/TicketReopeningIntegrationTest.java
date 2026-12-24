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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Reopening over the API (REQ-06, FS-2). Istanbul is three hours ahead of UTC.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TicketReopeningIntegrationTest {

    // Thursday 2026-12-17 at 10:00 in Istanbul. The window ends on Tuesday 2026-12-22 at 10:00.
    private static final Instant RESOLVED_AT = Instant.parse("2026-12-17T07:00:00Z");
    private static final Instant WINDOW_END = Instant.parse("2026-12-22T07:00:00Z");
    private static final Instant FRIDAY = Instant.parse("2026-12-18T07:00:00Z");

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private TicketService service;
    @MockBean private Clock clock;
    private long id;

    @BeforeEach
    void resolveTicketAfterOneHourOnHold() {
        when(clock.instant()).thenReturn(RESOLVED_AT.minusSeconds(3600));
        id = service.createTicket("Projector", "No picture", "owner").getId();
        service.assignTicket(id, "tech", 0L, "boss", UserRole.SUPERVISOR);
        long version = classify(TicketPriority.HIGH);
        version = service.startWork(id, version, "tech", UserRole.TECHNICIAN).getVersion();
        version = service.hold(id, version, "tech", UserRole.TECHNICIAN, "Waiting for a lamp").getVersion();
        when(clock.instant()).thenReturn(RESOLVED_AT);
        service.resume(id, version, "tech", UserRole.TECHNICIAN);
        resolve();
    }

    private long classify(TicketPriority priority) {
        return service.classifyTicket(id, TicketCategory.HARDWARE, priority, version(), UserRole.SUPERVISOR)
                .getVersion();
    }

    private void resolve() {
        service.resolve(id, version(), "tech", UserRole.TECHNICIAN, "Replaced the lamp");
    }

    private long version() {
        return service.getTicket(id).getVersion();
    }

    private JsonNode read(String path) throws Exception {
        return mapper.readTree(mvc.perform(get("/api/tickets/" + id + path))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    private JsonNode reopen(long ticketId, String caller, String role, Long version, int expected)
            throws Exception {
        var request = patch("/api/tickets/{id}/reopen", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.createObjectNode().put("version", version).toString());
        if (caller != null) {
            request.header("X-User-Id", caller);
        }
        if (role != null) {
            request.header("X-User-Role", role);
        }
        return mapper.readTree(mvc.perform(request)
                .andExpect(status().is(expected)).andReturn().getResponse().getContentAsString());
    }

    private JsonNode ownerReopens(int expected) throws Exception {
        return reopen(id, "owner", "REQUESTER", version(), expected);
    }

    @Test
    void ownerReopensTheTicket() throws Exception {
        when(clock.instant()).thenReturn(FRIDAY);

        var reopened = ownerReopens(200);

        assertThat(reopened.path("status").asText()).isEqualTo("REOPENED");
        assertThat(reopened.path("reopenCount").asInt()).isEqualTo(1);
        assertThat(reopened.path("assigneeId").asText()).isEqualTo("tech");
        // 8 working hours from Friday at 10:00 end on Monday at 10:00.
        assertThat(reopened.path("resolutionDeadline").asText()).isEqualTo("2026-12-21T07:00:00Z");
        assertThat(read("")).isEqualTo(reopened);
        var history = read("/history");
        var last = history.get(history.size() - 1);
        assertThat(last.path("oldStatus").asText()).isEqualTo("RESOLVED");
        assertThat(last.path("newStatus").asText()).isEqualTo("REOPENED");
        assertThat(last.path("changedBy").asText()).isEqualTo("owner");
    }

    @ParameterizedTest
    @CsvSource({"other,REQUESTER", "tech,TECHNICIAN", "boss,SUPERVISOR", ",REQUESTER", "owner,"})
    void onlyTheOwnerCanReopen(String caller, String role) throws Exception {
        var before = read("");

        reopen(id, caller, role, version(), 403);

        assertThat(read("")).isEqualTo(before);
    }

    @Test
    void unknownTicketAndWrongVersionsAreRejected() throws Exception {
        var before = read("");

        reopen(id, "owner", "REQUESTER", null, 400);
        reopen(id, "owner", "REQUESTER", version() - 1, 409);
        var unknown = reopen(999_999, "owner", "REQUESTER", 0L, 404);

        assertThat(unknown.path("message").asText()).contains("999999");
        assertThat(read("")).isEqualTo(before);
    }

    @Test
    void lateRequestIsRejectedBeforeTheClosingJobRuns() throws Exception {
        when(clock.instant()).thenReturn(WINDOW_END.plusSeconds(1));
        var before = read("");

        var error = ownerReopens(409);

        assertThat(error.path("message").asText()).contains("open a new ticket");
        assertThat(read("")).isEqualTo(before);
    }

    @Test
    void thirdReopeningIsRejected() throws Exception {
        ownerReopens(200);
        resolve();
        ownerReopens(200);
        resolve();
        var before = read("");

        var error = ownerReopens(409);

        assertThat(error.path("message").asText()).contains("open a new ticket");
        assertThat(before.path("reopenCount").asInt()).isEqualTo(2);
        assertThat(read("")).isEqualTo(before);
    }

    @Test
    void pausedTimeStartsAgainFromZero() throws Exception {
        assertThat(read("").path("pausedSeconds").asLong()).isEqualTo(3600);

        var reopened = ownerReopens(200);

        assertThat(reopened.path("pausedSeconds").asLong()).isZero();
        assertThat(read("").path("pausedSeconds").asLong()).isZero();
    }

    @Test
    void holdBeforeTheReopeningAddsNoTime() throws Exception {
        when(clock.instant()).thenReturn(FRIDAY);
        ownerReopens(200);

        classify(TicketPriority.MEDIUM);

        // 16 working hours from Friday at 10:00. The hour on hold on Thursday is not added.
        assertThat(read("").path("resolutionDeadline").asText()).isEqualTo("2026-12-22T07:00:00Z");
    }
}
