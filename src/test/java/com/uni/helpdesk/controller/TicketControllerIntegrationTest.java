package com.uni.helpdesk.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.dto.CreateTicketRequest;
import com.uni.helpdesk.repository.TicketRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Integration tests for ticket creation, retrieval and classification through HTTP endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TicketControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createsPersistsAndRetrievesTicket() throws Exception {
        String payload = """
                {
                  "title": "Lab wifi outage",
                  "description": "Eduroam drops every 5 minutes in Lab A-202.",
                  "requesterId": "acad-104"
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title").value("Lab wifi outage"))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long ticketId = createdJson.get("id").asLong();

        mockMvc.perform(get("/api/tickets/{id}", ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ticketId))
                .andExpect(jsonPath("$.requesterId").value("acad-104"))
                .andExpect(jsonPath("$.status").value("NEW"));

        mockMvc.perform(get("/api/tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void returnsEmptyListWhenThereAreNoTickets(@Autowired TicketRepository repository) throws Exception {
        repository.deleteAll();

        mockMvc.perform(get("/api/tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void rejectsBlankTitleWithBadRequest() throws Exception {
        String payload = """
                {
                  "title": "   ",
                  "description": "Missing title case",
                  "requesterId": "stu-2026-011"
                }
                """;

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_TICKET"));
    }

    @Test
    void rejectsTitleExceedingMaxLengthWithBadRequest() throws Exception {
        CreateTicketRequest request = new CreateTicketRequest(
                "x".repeat(Ticket.MAX_TITLE_LENGTH + 1),
                "Valid description for oversized title test",
                "stu-2026-011");

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_TICKET"))
                .andExpect(jsonPath("$.message", containsString("200")));
    }

    @Test
    void returnsNotFoundForUnknownTicketId() throws Exception {
        mockMvc.perform(get("/api/tickets/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("TICKET_NOT_FOUND"));
    }

    @Test
    void technicianClassifiesTicketSuccessfully() throws Exception {
        long ticketId = createSampleTicket("Printer jam in Room C-102", "stu-2026-077");

        mockMvc.perform(classificationRequest(ticketId, """
                        {"category": "HARDWARE", "priority": "HIGH", "version": 0}
                        """)
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ticketId))
                .andExpect(jsonPath("$.category").value("HARDWARE"))
                .andExpect(jsonPath("$.priority").value("HIGH"));

        mockMvc.perform(get("/api/tickets/{id}", ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("HARDWARE"))
                .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @ParameterizedTest
    @CsvSource({"UNKNOWN, HIGH", "NETWORK, URGENT"})
    void rejectsInvalidClassificationEnum(String category, String priority) throws Exception {
        long ticketId = createSampleTicket("Invalid classification", "stu-2026-082");

        mockMvc.perform(classificationRequest(ticketId, """
                        {"category": "%s", "priority": "%s", "version": 0}
                        """.formatted(category, priority))
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void rejectsClassificationWithoutRoleWithForbidden() throws Exception {
        long ticketId = createSampleTicket("Missing caller role", "stu-2026-081");

        mockMvc.perform(classificationRequest(ticketId, """
                        {"category": "NETWORK", "priority": "HIGH", "version": 0}
                        """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    void rejectsClassificationByRequesterWithForbidden() throws Exception {
        long ticketId = createSampleTicket("VPN login error", "stu-2026-078");

        mockMvc.perform(classificationRequest(ticketId, """
                        {"category": "NETWORK", "priority": "MEDIUM", "version": 0}
                        """)
                        .header("X-User-Role", "REQUESTER"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));

        mockMvc.perform(get("/api/tickets/{id}", ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category", nullValue()))
                .andExpect(jsonPath("$.priority", nullValue()));
    }

    @Test
    void rejectsClassificationWithMissingPriorityWithBadRequest() throws Exception {
        long ticketId = createSampleTicket("Lab account locked", "stu-2026-079");

        mockMvc.perform(classificationRequest(ticketId, """
                        {"category": "ACCOUNT", "version": 0}
                        """)
                        .header("X-User-Role", "SUPERVISOR"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_TICKET"));
    }

    @Test
    void rejectsClassificationWithInvalidRoleHeaderWithBadRequest() throws Exception {
        long ticketId = createSampleTicket("Software install request", "stu-2026-080");

        mockMvc.perform(classificationRequest(ticketId, """
                        {"category": "SOFTWARE", "priority": "LOW", "version": 0}
                        """)
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void rejectsClosedTicketClassificationWithConflict(@Autowired JdbcTemplate db) throws Exception {
        long id = createSampleTicket("Resolved VPN problem", "staff-8");
        // Isolate the classification endpoint from the rest of the lifecycle.
        db.update("update tickets set status = 'CLOSED' where id = ?", id);

        mockMvc.perform(classificationRequest(id, """
                        {"category": "NETWORK", "priority": "HIGH", "version": 0}
                        """).header("X-User-Role", "SUPERVISOR"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("TICKET_CONFLICT"));

        mockMvc.perform(get("/api/tickets/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"))
                .andExpect(jsonPath("$.category").value(nullValue()))
                .andExpect(jsonPath("$.priority").value(nullValue()))
                .andExpect(jsonPath("$.version").value(0));
    }

    @Test
    void rejectsClassificationWithAnOldVersionAndKeepsTheTicket() throws Exception {
        long id = createSampleTicket("Projector has no picture", "acad-105");
        long seenVersion = readTicket(id).get("version").asLong();

        // Both technicians opened the same version. The first one classifies the ticket.
        mockMvc.perform(classificationRequest(id, """
                        {"category": "HARDWARE", "priority": "HIGH", "version": %d}
                        """.formatted(seenVersion))
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isOk());
        JsonNode afterFirst = readTicket(id);
        assertThat(afterFirst.get("version").asLong()).isGreaterThan(seenVersion);

        // The second one still sends the old version.
        mockMvc.perform(classificationRequest(id, """
                        {"category": "NETWORK", "priority": "CRITICAL", "version": %d}
                        """.formatted(seenVersion))
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("TICKET_CONFLICT"));

        JsonNode afterSecond = readTicket(id);
        assertThat(afterSecond.get("category").asText()).isEqualTo("HARDWARE");
        assertThat(afterSecond.get("priority").asText()).isEqualTo("HIGH");
        for (String field : List.of("resolutionDeadline", "firstResponseDeadline", "version")) {
            assertThat(afterSecond.get(field)).as(field).isEqualTo(afterFirst.get(field));
        }
    }

    @Test
    void rejectsClassificationWithoutAVersionAndKeepsTheTicket() throws Exception {
        long id = createSampleTicket("Keyboard does not work", "acad-106");
        JsonNode before = readTicket(id);

        mockMvc.perform(classificationRequest(id, """
                        {"category": "HARDWARE", "priority": "HIGH"}
                        """)
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_TICKET"))
                .andExpect(jsonPath("$.message", containsString("version")));

        assertThat(readTicket(id)).isEqualTo(before);
    }

    @Test
    void rejectsClassificationWithADecimalVersionAndKeepsTheTicket() throws Exception {
        long id = createSampleTicket("Mouse does not work", "acad-107");
        JsonNode before = readTicket(id);

        mockMvc.perform(classificationRequest(id, """
                        {"category": "HARDWARE", "priority": "HIGH", "version": 0.9}
                        """)
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));

        assertThat(readTicket(id)).isEqualTo(before);
    }

    // The ticket has version 1, so version 0 is old. An empty value means that it is not sent.
    @ParameterizedTest
    @CsvSource({"REQUESTER, ", "REQUESTER, 0", ", ", ", 0"})
    void checksTheRoleBeforeTheVersion(String role, Long version) throws Exception {
        long id = createSampleTicket("Monitor stays black", "acad-108");
        mockMvc.perform(classificationRequest(id, """
                        {"category": "HARDWARE", "priority": "HIGH", "version": 0}
                        """)
                        .header("X-User-Role", "TECHNICIAN"))
                .andExpect(status().isOk());
        JsonNode before = readTicket(id);
        assertThat(before.get("version").asLong()).isEqualTo(1);

        String versionField = version == null ? "" : ", \"version\": " + version;
        MockHttpServletRequestBuilder request = classificationRequest(id, """
                {"category": "NETWORK", "priority": "LOW"%s}
                """.formatted(versionField));
        if (role != null) {
            request.header("X-User-Role", role);
        }
        mockMvc.perform(request)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));

        JsonNode after = readTicket(id);
        for (String field : List.of("category", "priority", "resolutionDeadline", "firstResponseDeadline", "version")) {
            assertThat(after.get(field)).as(field).isEqualTo(before.get(field));
        }
    }

    @Test
    void returnsNotFoundWhenClassifyingUnknownTicket() throws Exception {
        mockMvc.perform(classificationRequest(999999L, """
                        {"category": "NETWORK", "priority": "HIGH", "version": 0}
                        """)
                        .header("X-User-Role", "SUPERVISOR"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("TICKET_NOT_FOUND"));
    }

    private JsonNode readTicket(long id) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/tickets/{id}", id))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private MockHttpServletRequestBuilder classificationRequest(long ticketId, String payload) {
        return patch("/api/tickets/{id}/classify", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload);
    }

    private long createSampleTicket(String title, String requesterId) throws Exception {
        CreateTicketRequest request = new CreateTicketRequest(
                title,
                "Detailed description for integration test.",
                requesterId);

        MvcResult result = mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
