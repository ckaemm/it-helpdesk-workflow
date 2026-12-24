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
import com.uni.helpdesk.service.ClosingJob;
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
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TicketLifecycleIntegrationTest {
    private static final String NOTE = "Replaced the lamp and verified output";
    private static final Instant NOW = Instant.parse("2026-12-18T13:30:00Z");

    @Autowired private ClosingJob closingJob;
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private TicketService service;
    @Autowired private JdbcTemplate db;
    @MockBean private Clock clock;
    private long id;

    @BeforeEach
    void start() {
        when(clock.instant()).thenReturn(NOW);
        id = service.createTicket("Projector", "No picture", "owner").getId();
        var assigned = service.assignTicket(id, "tech", 0L, "boss", UserRole.SUPERVISOR);
        assertThat(assigned.getVersion()).isEqualTo(1);
        var classified = classify(TicketPriority.HIGH);
        service.startWork(id, classified, "tech", UserRole.TECHNICIAN);
    }

    private long classify(TicketPriority priority) {
        long version = service.getTicket(id).getVersion();
        return service.classifyTicket(id, TicketCategory.HARDWARE, priority, version, UserRole.SUPERVISOR).getVersion();
    }

    private JsonNode read(String path) throws Exception {
        return mapper.readTree(mvc.perform(get("/api/tickets/" + id + path))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    private JsonNode act(String action, String actor, String role, String text, long version, int expected)
            throws Exception {
        var body = mapper.createObjectNode().put("version", version);
        if (text != null) {
            body.put(action.equals("resolve") ? "resolutionNote" : "reason", text);
        }
        return mapper.readTree(mvc.perform(patch("/api/tickets/{id}/" + action, id)
                        .header("X-User-Id", actor).header("X-User-Role", role)
                        .contentType(MediaType.APPLICATION_JSON).content(body.toString()))
                .andExpect(status().is(expected)).andReturn().getResponse().getContentAsString());
    }

    private JsonNode tech(String action, String text, int expected) throws Exception {
        return act(action, "tech", "TECHNICIAN", text, read("").get("version").asLong(), expected);
    }

    @Test
    void historyIdentifiesTheCallerAndSkipsReassignment() throws Exception {
        var history = read("/history");
        assertThat(history.size()).isEqualTo(2);
        assertThat(history.at("/0/oldStatus").asText()).isEqualTo("NEW");
        assertThat(history.at("/0/newStatus").asText()).isEqualTo("ASSIGNED");
        assertThat(history.at("/0/changedBy").asText()).isEqualTo("boss");
        assertThat(history.at("/1/changedBy").asText()).isEqualTo("tech");
        assertThat(history.at("/1/changedAt").asText()).isEqualTo(NOW.toString());
        service.assignTicket(id, "other", 3L, "boss", UserRole.SUPERVISOR);
        assertThat(read("/history")).isEqualTo(history);
    }

    @ParameterizedTest
    @ValueSource(ints = {15, 2000})
    void resolvesAtBothLimitsAndOwnerConfirms(int length) throws Exception {
        when(clock.instant()).thenReturn(NOW.plusSeconds(60));
        var resolved = tech("resolve", " " + "a".repeat(length) + " ", 200);
        assertThat(resolved.path("status").asText()).isEqualTo("RESOLVED");
        assertThat(resolved.path("resolvedAt").asText()).isEqualTo(NOW.plusSeconds(60).toString());
        assertThat(read("").path("resolutionNote").asText()).isEqualTo("a".repeat(length));
        act("close", "owner", "REQUESTER", null, 4, 200);
        assertThat(read("").path("status").asText()).isEqualTo("CLOSED");
        assertThat(read("/history").size()).isEqualTo(4);
    }

    @Test
    void invalidNotesAndForbiddenActorsLeaveNoTrace() throws Exception {
        var before = read("");
        for (String note : new String[] {null, "   ", "a".repeat(14) + " ", "a".repeat(2001)}) {
            tech("resolve", note, 400);
        }
        act("resolve", "other", "TECHNICIAN", NOTE, 3, 403);
        act("resolve", "owner", "REQUESTER", NOTE, 3, 403);
        act("resolve", "tech", "TECHNICIAN", NOTE, 2, 409);
        act("close", "owner", "REQUESTER", null, 3, 409);
        assertThat(read("")).isEqualTo(before);
        assertThat(read("/history").size()).isEqualTo(2);
    }

    @Test
    void supervisorClosureNeedsARecordedReason() throws Exception {
        act("resolve", "boss", "SUPERVISOR", NOTE, 3, 200);
        tech("resolve", NOTE, 409);
        act("close", "another", "REQUESTER", null, 4, 403);
        act("close", "tech", "TECHNICIAN", null, 4, 403);
        act("close", "boss", "SUPERVISOR", "  ", 4, 400);
        act("close", "boss", "SUPERVISOR", "Owner confirmed by phone", 4, 200);
        assertThat(read("/history").at("/3/reason").asText()).isEqualTo("Owner confirmed by phone");
        act("close", "boss", "SUPERVISOR", "Again", 5, 409);
        assertThat(read("/history").size()).isEqualTo(4);
    }

    @ParameterizedTest
    @ValueSource(strings = {"start", "resolve"})
    void reopenedTicketHasTwoValidPaths(String action) throws Exception {
        // #9 owns entry into REOPENED.
        db.update("update tickets set status = 'REOPENED' where id = ?", id);
        if (action.equals("resolve")) {
            tech(action, "short", 400);
        }
        var updated = tech(action, NOTE, 200);
        assertThat(updated.path("status").asText()).isEqualTo(
                action.equals("start") ? "IN_PROGRESS" : "RESOLVED");
        assertThat(read("/history").at("/2/oldStatus").asText()).isEqualTo("REOPENED");
    }

    @Test
    void accountsForWeekendBySegmentWithoutCreditingItTwice() throws Exception {
        var held = tech("hold", "  Waiting for parts  ", 200);
        assertThat(held.path("status").asText()).isEqualTo("ON_HOLD");
        assertThat(held.path("onHoldSince").asText()).isEqualTo(NOW.toString());
        assertThat(read("/history").at("/2/reason").asText()).isEqualTo("Waiting for parts");
        tech("resolve", NOTE, 409);
        tech("hold", "again", 409);
        when(clock.instant()).thenReturn(Instant.parse("2026-12-21T05:30:00Z"));
        classify(TicketPriority.CRITICAL);
        when(clock.instant()).thenReturn(Instant.parse("2026-12-21T06:30:00Z"));
        var resumed = tech("resume", null, 200);
        assertThat(resumed.path("status").asText()).isEqualTo("IN_PROGRESS");
        assertThat(resumed.path("onHoldSince").isNull()).isTrue();
        assertThat(resumed.path("pausedSeconds").asLong()).isEqualTo(7200);
        // Monday 08:30 + 4 critical hours + the last hour of hold = 13:30 Istanbul.
        assertThat(read("").path("resolutionDeadline").asText()).isEqualTo("2026-12-21T10:30:00Z");
        assertThat(read("/history").size()).isEqualTo(4);
    }

    @Test
    void invalidHoldsAndResumesDoNotChangeTicketOrHistory() throws Exception {
        var before = read("");
        tech("resume", null, 409);
        tech("hold", null, 400);
        tech("hold", "   ", 400);
        act("hold", "other", "TECHNICIAN", "parts", 3, 403);
        act("hold", "tech", "TECHNICIAN", "parts", 2, 409);
        assertThat(read("")).isEqualTo(before);
        assertThat(read("/history").size()).isEqualTo(2);
        act("hold", "boss", "SUPERVISOR", "parts", 3, 200);
        act("resume", "other", "TECHNICIAN", null, 4, 403);
        act("resume", "boss", "SUPERVISOR", null, 4, 200);
        assertThat(read("").path("resolutionDeadline").asText()).isEqualTo("2026-12-21T13:30:00Z");
    }

    @Test
    void atRiskClockFreezesAndMultipleHoldsAccumulateAcrossLunchAndOvernight() throws Exception {
        // HIGH due Monday 16:30. Hold at 16:10 until Tuesday 12:20.
        when(clock.instant()).thenReturn(Instant.parse("2026-12-21T13:10:00Z"));
        tech("hold", "Access needed", 200);
        when(clock.instant()).thenReturn(Instant.parse("2026-12-22T09:20:00Z"));
        assertThat(read("").path("slaState").asText()).isEqualTo("AT_RISK");
        var first = tech("resume", null, 200);
        assertThat(first.path("pausedSeconds").asLong()).isEqualTo(18600);
        assertThat(first.path("resolutionDeadline").asText()).isEqualTo("2026-12-22T10:40:00Z");
        tech("hold", "Second hold", 200);
        when(clock.instant()).thenReturn(Instant.parse("2026-12-22T10:40:00Z"));
        var second = tech("resume", null, 200);
        assertThat(second.path("pausedSeconds").asLong()).isEqualTo(19800);
        assertThat(second.path("resolutionDeadline").asText()).isEqualTo("2026-12-22T11:00:00Z");
        assertThat(second.path("slaState").asText()).isEqualTo("AT_RISK");
    }

    @Test
    void holdsCannotEraseAnExistingBreach() throws Exception {
        when(clock.instant()).thenReturn(Instant.parse("2026-12-21T13:30:00Z"));
        tech("hold", "parts", 200);
        when(clock.instant()).thenReturn(Instant.parse("2026-12-22T13:30:00Z"));
        classify(TicketPriority.LOW);
        assertThat(read("").path("slaState").asText()).isEqualTo("BREACHED");
        var resumed = tech("resume", null, 200);
        assertThat(resumed.path("resolutionDeadline").asText()).isEqualTo("2026-12-21T13:30:00Z");
        assertThat(resumed.path("slaState").asText()).isEqualTo("BREACHED");
    }

    @Test
    void criticalHoldCrossingWeekendPreservesOnTrackState() throws Exception {
        classify(TicketPriority.CRITICAL);
        tech("hold", "Waiting for lab access", 200);
        when(clock.instant()).thenReturn(Instant.parse("2026-12-21T06:30:00Z"));
        assertThat(read("").path("slaState").asText()).isEqualTo("ON_TRACK");
        var resumed = tech("resume", null, 200);
        assertThat(resumed.path("pausedSeconds").asLong()).isEqualTo(65 * 3600);
        assertThat(resumed.path("resolutionDeadline").asText()).isEqualTo("2026-12-21T10:30:00Z");
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-12-18T17:00:00Z", "2026-12-19T17:00:00Z"})
    void jobHonorsIstanbulCutoffAndDoesNotDuplicateHistory(String resolution) throws Exception {
        when(clock.instant()).thenReturn(Instant.parse(resolution));
        tech("resolve", NOTE, 200);
        var resolved = read("");
        Instant deadline = Instant.parse("2026-12-23T17:00:00Z");
        for (int offset : new int[] {-1, 0}) {
            when(clock.instant()).thenReturn(deadline.plusSeconds(offset));
            closingJob.closeExpiredTickets();
            assertThat(read("")).isEqualTo(resolved);
        }
        when(clock.instant()).thenReturn(deadline.plusSeconds(1));
        closingJob.closeExpiredTickets();
        var closed = read("");
        assertThat(closed.path("status").asText()).isEqualTo("CLOSED");
        assertThat(closed.path("resolvedAt")).isEqualTo(resolved.path("resolvedAt"));
        assertThat(closed.path("version").asLong()).isEqualTo(5);
        closingJob.closeExpiredTickets();
        assertThat(read("")).isEqualTo(closed);
        assertThat(read("/history").size()).isEqualTo(4);
        assertThat(read("/history").at("/3/changedBy").asText()).isEqualTo("SYSTEM");
    }
}
