package com.uni.helpdesk.acceptance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Acceptance tests for the scenarios in section 7 of the SRS. Every step uses only the API.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TicketScenariosAcceptanceTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final String OWNER = "staff-12";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockBean
    private Clock clock;

    private record Answer(int status, JsonNode body) {
        String text(String field) {
            return body.path(field).asText();
        }
    }

    @Test
    @DisplayName("SC-1: a projector fault is reported, solved in time and confirmed by the owner")
    void normalFlow() throws Exception {
        timeIs("2026-12-21T10:00");
        Answer created = createTicket("Projector in B-104 does not turn on");
        long id = created.body().path("id").asLong();
        assertThat(created.status()).isEqualTo(201);
        assertThat(created.text("status")).isEqualTo("NEW");

        timeIs("2026-12-21T10:05");
        Answer classified = actOnCurrentVersion(id, "classify", "tech-a", "TECHNICIAN",
                Map.of("category", "HARDWARE", "priority", "HIGH"));
        assertThat(classified.status()).isEqualTo(200);
        assertThat(classified.text("resolutionDeadline")).isEqualTo(istanbul("2026-12-22T10:05").toString());
        assertThat(classified.text("firstResponseDeadline")).isEqualTo(istanbul("2026-12-21T11:00").toString());

        timeIs("2026-12-21T10:10");
        Answer assigned = actOnCurrentVersion(id, "assign", "tech-a", "TECHNICIAN", Map.of("technicianId", "tech-a"));
        assertThat(assigned.text("status")).isEqualTo("ASSIGNED");
        assertThat(assigned.text("assigneeId")).isEqualTo("tech-a");
        assertThat(assigned.text("firstResponseAt")).isEqualTo(istanbul("2026-12-21T10:10").toString());
        assertThat(assigned.text("firstResponseLate")).isEqualTo("false");

        timeIs("2026-12-21T10:15");
        Answer started = actOnCurrentVersion(id, "start", "tech-a", "TECHNICIAN", Map.of());
        assertThat(started.text("status")).isEqualTo("IN_PROGRESS");

        timeIs("2026-12-21T11:30");
        Answer resolved = actOnCurrentVersion(id, "resolve", "tech-a", "TECHNICIAN",
                Map.of("resolutionNote", "Lamp replaced and tested"));
        assertThat(resolved.text("status")).isEqualTo("RESOLVED");

        timeIs("2026-12-21T11:45");
        Answer closed = actOnCurrentVersion(id, "close", OWNER, "REQUESTER", Map.of());
        assertThat(closed.status()).isEqualTo(200);

        Answer end = ticket(id);
        assertThat(end.text("status")).isEqualTo("CLOSED");
        assertThat(end.text("resolutionNote")).isEqualTo("Lamp replaced and tested");
        assertThat(end.text("slaState")).isEqualTo("ON_TRACK");
        assertThat(history(id).findValuesAsText("newStatus"))
                .containsExactly("ASSIGNED", "IN_PROGRESS", "RESOLVED", "CLOSED");
    }

    @Test
    @DisplayName("SC-2: the owner reopens a ticket one second too late and is told to open a new one")
    void reopeningTooLate() throws Exception {
        long id = ticketResolvedOnThursdayAtTen();

        timeIs("2026-12-22T10:00:01");
        Answer rejected = actOnCurrentVersion(id, "reopen", OWNER, "REQUESTER", Map.of());

        assertThat(rejected.status()).isEqualTo(409);
        assertThat(rejected.text("message")).contains("open a new ticket");
        assertThat(ticket(id).body().path("reopenCount").asInt()).isZero();
        assertThat(ticket(id).text("status")).isEqualTo("RESOLVED");
        assertThat(history(id)).hasSize(3);
    }

    @Test
    @DisplayName("SC-2: reopening is accepted until the last second, but not a third time")
    void reopeningInsideTheWindow() throws Exception {
        long id = ticketResolvedOnThursdayAtTen();

        timeIs("2026-12-22T10:00:00");
        Answer reopened = actOnCurrentVersion(id, "reopen", OWNER, "REQUESTER", Map.of());
        assertThat(reopened.status()).isEqualTo(200);
        assertThat(reopened.text("status")).isEqualTo("REOPENED");
        assertThat(reopened.body().path("reopenCount").asInt()).isEqualTo(1);

        resolve(id);
        assertThat(actOnCurrentVersion(id, "reopen", OWNER, "REQUESTER", Map.of()).status()).isEqualTo(200);
        resolve(id);
        Answer third = actOnCurrentVersion(id, "reopen", OWNER, "REQUESTER", Map.of());
        assertThat(third.status()).isEqualTo(409);
        assertThat(third.text("message")).contains("open a new ticket");
        assertThat(ticket(id).text("status")).isEqualTo("RESOLVED");
        assertThat(ticket(id).body().path("reopenCount").asInt()).isEqualTo(2);
    }

    @Test
    @DisplayName("SC-3: two technicians take the same ticket at the same time and only one gets it")
    void concurrentFlow() throws Exception {
        timeIs("2026-12-21T10:00");
        long id = createTicket("No network in the exam room").body().path("id").asLong();
        long version = ticket(id).body().path("version").asLong();

        bothRequestsReadTheSameVersion();
        List<Answer> answers = inParallel(
                () -> act(id, "assign", "tech-a", "TECHNICIAN", Map.of("technicianId", "tech-a", "version", version)),
                () -> act(id, "assign", "tech-b", "TECHNICIAN", Map.of("technicianId", "tech-b", "version", version)));

        assertThat(answers).extracting(Answer::status).containsExactlyInAnyOrder(200, 409);
        boolean firstWon = answers.get(0).status() == 200;
        String winner = firstWon ? "tech-a" : "tech-b";
        String loser = firstWon ? "tech-b" : "tech-a";

        Answer reloaded = ticket(id);
        assertThat(reloaded.text("status")).isEqualTo("ASSIGNED");
        assertThat(reloaded.text("assigneeId")).isEqualTo(winner);

        Answer secondTry = actOnCurrentVersion(id, "assign", loser, "TECHNICIAN", Map.of("technicianId", loser));
        assertThat(secondTry.status()).isEqualTo(403);
        assertThat(ticket(id).text("assigneeId")).isEqualTo(winner);
        assertThat(history(id)).hasSize(1);
    }

    @Test
    @DisplayName("SC-4: a ticket is not resolved without permission or without a note")
    void resolvingWithoutPermissionOrNote() throws Exception {
        timeIs("2026-12-21T10:00");
        long id = createTicket("Printer does not print").body().path("id").asLong();
        actOnCurrentVersion(id, "classify", "tech-a", "TECHNICIAN", Map.of("category", "HARDWARE", "priority", "HIGH"));
        actOnCurrentVersion(id, "assign", "tech-a", "TECHNICIAN", Map.of("technicianId", "tech-a"));
        actOnCurrentVersion(id, "start", "tech-a", "TECHNICIAN", Map.of());
        JsonNode ticketBefore = ticket(id).body();
        JsonNode historyBefore = history(id);
        assertThat(ticketBefore.path("status").asText()).isEqualTo("IN_PROGRESS");

        Map<String, Object> note = Map.of("resolutionNote", "Changed the toner and tested");
        assertThat(actOnCurrentVersion(id, "resolve", OWNER, "REQUESTER", note).status()).isEqualTo(403);
        assertThat(actOnCurrentVersion(id, "resolve", "tech-b", "TECHNICIAN", note).status()).isEqualTo(403);
        assertThat(actOnCurrentVersion(id, "resolve", "tech-a", "TECHNICIAN", Map.of("resolutionNote", "   "))
                .status()).isEqualTo(400);

        assertThat(ticket(id).body()).isEqualTo(ticketBefore);
        assertThat(history(id)).isEqualTo(historyBefore);
    }

    private long ticketResolvedOnThursdayAtTen() throws Exception {
        timeIs("2026-12-17T10:00");
        long id = createTicket("Projector in B-104 does not turn on").body().path("id").asLong();
        actOnCurrentVersion(id, "classify", "tech-a", "TECHNICIAN", Map.of("category", "HARDWARE", "priority", "HIGH"));
        actOnCurrentVersion(id, "assign", "tech-a", "TECHNICIAN", Map.of("technicianId", "tech-a"));
        actOnCurrentVersion(id, "start", "tech-a", "TECHNICIAN", Map.of());
        resolve(id);
        return id;
    }

    private void resolve(long id) throws Exception {
        Answer resolved = actOnCurrentVersion(id, "resolve", "tech-a", "TECHNICIAN",
                Map.of("resolutionNote", "Lamp replaced and tested"));
        assertThat(resolved.text("status")).isEqualTo("RESOLVED");
    }

    private static Instant istanbul(String localTime) {
        return LocalDateTime.parse(localTime).atZone(ISTANBUL).toInstant();
    }

    private void timeIs(String localTime) {
        when(clock.instant()).thenReturn(istanbul(localTime));
    }

    // The service reads the clock after the version check, so both requests wait there for each other.
    private void bothRequestsReadTheSameVersion() {
        CyclicBarrier bothChecked = new CyclicBarrier(2);
        AtomicInteger calls = new AtomicInteger();
        Instant now = clock.instant();
        when(clock.instant()).thenAnswer(invocation -> {
            if (calls.incrementAndGet() <= 2) {
                bothChecked.await(10, TimeUnit.SECONDS);
            }
            return now;
        });
    }

    private Answer createTicket(String title) throws Exception {
        return send(post("/api/tickets"), Map.of(
                "title", title, "description", "Reported before the lecture at 14:00.", "requesterId", OWNER));
    }

    private Answer ticket(long id) throws Exception {
        return send(get("/api/tickets/{id}", id), Map.of());
    }

    private JsonNode history(long id) throws Exception {
        return send(get("/api/tickets/{id}/history", id), Map.of()).body();
    }

    private Answer actOnCurrentVersion(long id, String action, String user, String role, Map<String, Object> body)
            throws Exception {
        var withVersion = new HashMap<>(body);
        withVersion.put("version", ticket(id).body().path("version").asLong());
        return act(id, action, user, role, withVersion);
    }

    private Answer act(long id, String action, String user, String role, Map<String, Object> body) throws Exception {
        return send(patch("/api/tickets/{id}/" + action, id)
                .header("X-User-Id", user).header("X-User-Role", role), body);
    }

    private Answer send(MockHttpServletRequestBuilder request, Map<String, Object> body) throws Exception {
        var response = mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(body))).andReturn().getResponse();
        return new Answer(response.getStatus(), mapper.readTree(response.getContentAsString()));
    }

    private static List<Answer> inParallel(Callable<Answer> first, Callable<Answer> second) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Answer> firstAnswer = executor.submit(first);
            Future<Answer> secondAnswer = executor.submit(second);
            return List.of(firstAnswer.get(30, TimeUnit.SECONDS), secondAnswer.get(30, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
        }
    }
}
