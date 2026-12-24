package com.uni.helpdesk.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class TicketStartIntegrationTest {
    private static final Instant NOW = Instant.parse("2026-12-21T07:00:00Z");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TicketService service;

    @MockBean
    private Clock clock;

    private long id;
    private long assignedVersion;

    @BeforeEach
    void assignBeforeClassification() {
        when(clock.instant()).thenReturn(NOW);
        id = service.createTicket("Lamp fault", "No picture", "owner").getId();
        assignedVersion = service.assignTicket(id, "tech-a", 0L, "tech-a", UserRole.TECHNICIAN).getVersion();
    }

    private long classify() {
        return service.classifyTicket(id, TicketCategory.HARDWARE, TicketPriority.HIGH,
                service.getTicket(id).getVersion(), UserRole.TECHNICIAN).getVersion();
    }

    private MockHttpServletRequestBuilder start(String user, String role, String version) {
        var request = patch("/api/tickets/{id}/start", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(version == null ? "{}" : "{\"version\":" + version + "}");
        if (user != null) {
            request.header("X-User-Id", user);
        }
        if (role != null) {
            request.header("X-User-Role", role);
        }
        return request;
    }

    private String readTicket() throws Exception {
        return mvc.perform(get("/api/tickets/{id}", id)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    @ParameterizedTest
    @CsvSource({"tech-a, TECHNICIAN", "manager, SUPERVISOR"})
    void startsClassifiedWorkOnlyOnce(String user, String role) throws Exception {
        long version = classify();
        Instant started = NOW.plusSeconds(60);
        when(clock.instant()).thenReturn(started);
        mvc.perform(start(user, role, Long.toString(version)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.updatedAt").value(started.toString()))
                .andExpect(jsonPath("$.assigneeId").value("tech-a"))
                .andExpect(jsonPath("$.version").value((int) version + 1));

        mvc.perform(get("/api/tickets/{id}", id))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        String before = readTicket();
        mvc.perform(start(user, role, Long.toString(version + 1)))
                .andExpect(status().isConflict());
        assertThat(readTicket()).isEqualTo(before);
    }

    @Test
    void assignmentCanPrecedeClassificationButWorkCannot() throws Exception {
        String before = readTicket();
        mvc.perform(start("tech-a", "TECHNICIAN", Long.toString(assignedVersion)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("TICKET_CONFLICT"));
        assertThat(readTicket()).isEqualTo(before);
    }

    @ParameterizedTest
    @CsvSource({"tech-b,TECHNICIAN", "owner,REQUESTER", ",SUPERVISOR", "tech-a,", "'  ',TECHNICIAN"})
    void rejectsUnauthorizedStart(String user, String role) throws Exception {
        long version = classify();
        String before = readTicket();
        mvc.perform(start(user, role, Long.toString(version))).andExpect(status().isForbidden());
        assertThat(readTicket()).isEqualTo(before);
    }

    @ParameterizedTest
    @CsvSource({",400", "1.5,400", "0,409"})
    void rejectsInvalidOrStaleVersion(String version, int expected) throws Exception {
        classify();
        String before = readTicket();
        mvc.perform(start("tech-a", "TECHNICIAN", version)).andExpect(status().is(expected));
        assertThat(readTicket()).isEqualTo(before);
    }

    @Test
    void reportsUnknownTicket() throws Exception {
        id = Long.MAX_VALUE;
        mvc.perform(start("manager", "SUPERVISOR", "0"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("TICKET_NOT_FOUND"));
    }
}
