package com.uni.helpdesk.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.TicketCategory;
import com.uni.helpdesk.domain.TicketPriority;
import com.uni.helpdesk.domain.TicketStatus;
import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.service.TicketService;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Integration tests for REQ-15: two callers change the same ticket version concurrently.
 *
 * <p>The service reads the clock after the version check and before saving. The clock of this test
 * makes both requests wait there for each other, so both have passed the check before one is saved.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ParallelAssignmentIntegrationTest {

    private static final Instant NOW = Instant.parse("2026-12-21T07:10:00Z");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketService ticketService;

    @MockBean
    private Clock clock;

    private long ticketId;

    @BeforeEach
    void createTicket() {
        when(clock.instant()).thenReturn(NOW);
        ticketId = ticketService.createTicket("Projector fault", "No picture in B-104.", "staff-12").getId();
    }

    private void synchronizeAfterVersionCheck() {
        CyclicBarrier bothPassedTheCheck = new CyclicBarrier(2);
        AtomicInteger calls = new AtomicInteger();
        when(clock.instant()).thenAnswer(invocation -> {
            if (calls.incrementAndGet() <= 2) {
                bothPassedTheCheck.await(10, TimeUnit.SECONDS);
            }
            return NOW;
        });
    }

    @Test
    void savesOnlyOneOfTwoParallelAssignments() throws Exception {
        synchronizeAfterVersionCheck();
        List<String> results = runInParallel(takeWithService("tech-a"), takeWithService("tech-b"));

        assertThat(results).containsOnlyOnce("rejected");
        String winner = results.get(0).equals("rejected") ? results.get(1) : results.get(0);
        Ticket saved = ticketService.getTicket(ticketId);
        assertThat(saved.getAssigneeId()).isEqualTo(winner);
        assertThat(saved.getVersion()).isEqualTo(1);
    }

    @Test
    void answersOneOfTwoParallelRequestsWithConflict() throws Exception {
        synchronizeAfterVersionCheck();
        List<Integer> statuses = runInParallel(takeWithHttp("tech-a"), takeWithHttp("tech-b"));

        assertThat(statuses).containsExactlyInAnyOrder(200, 409);
    }

    @Test
    void concurrentHoldAndResolutionRecordOnlyTheWinningTransition() throws Exception {
        ticketService.assignTicket(ticketId, "tech-a", 0L, "tech-a", UserRole.TECHNICIAN);
        ticketService.classifyTicket(ticketId, TicketCategory.HARDWARE, TicketPriority.HIGH, 1L, UserRole.TECHNICIAN);
        ticketService.startWork(ticketId, 2L, "tech-a", UserRole.TECHNICIAN);
        synchronizeAfterVersionCheck();

        List<Integer> statuses = runInParallel(
                () -> mockMvc.perform(patch("/api/tickets/{id}/hold", ticketId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"reason":"Waiting for parts","version":3}
                                        """)
                                .header("X-User-Id", "tech-a").header("X-User-Role", "TECHNICIAN"))
                        .andReturn().getResponse().getStatus(),
                () -> mockMvc.perform(patch("/api/tickets/{id}/resolve", ticketId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"resolutionNote":"Installed a replacement","version":3}
                                        """)
                                .header("X-User-Id", "boss").header("X-User-Role", "SUPERVISOR"))
                        .andReturn().getResponse().getStatus());

        assertThat(statuses).containsExactlyInAnyOrder(200, 409);
        boolean held = statuses.get(0) == 200;
        Ticket ticket = ticketService.getTicket(ticketId);
        assertThat(ticket.getVersion()).isEqualTo(4);
        assertThat(ticket.getStatus()).isEqualTo(held ? TicketStatus.ON_HOLD : TicketStatus.RESOLVED);
        assertThat(ticket.getResolvedAt()).isEqualTo(held ? null : NOW);
        assertThat(ticket.getOnHoldSince()).isEqualTo(held ? NOW : null);
        var history = ticketService.history(ticketId);
        assertThat(history).hasSize(3);
        assertThat(history.get(2).newStatus()).isEqualTo(ticket.getStatus());
        assertThat(history.get(2).changedBy()).isEqualTo(held ? "tech-a" : "boss");
    }

    private Callable<String> takeWithService(String technicianId) {
        return () -> {
            try {
                ticketService.assignTicket(ticketId, technicianId, 0L, technicianId, UserRole.TECHNICIAN);
                return technicianId;
            } catch (OptimisticLockingFailureException ex) {
                return "rejected";
            }
        };
    }

    private Callable<Integer> takeWithHttp(String technicianId) {
        return () -> mockMvc.perform(patch("/api/tickets/{id}/assign", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"technicianId": "%s", "version": 0}
                                """.formatted(technicianId))
                        .header("X-User-Id", technicianId)
                        .header("X-User-Role", "TECHNICIAN"))
                .andReturn().getResponse().getStatus();
    }

    private static <T> List<T> runInParallel(Callable<T> first, Callable<T> second) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<T> results = new ArrayList<>();
            for (Future<T> future : executor.invokeAll(List.of(first, second), 30, TimeUnit.SECONDS)) {
                results.add(future.get());
            }
            return results;
        } finally {
            executor.shutdownNow();
        }
    }
}
