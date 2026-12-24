package com.uni.helpdesk.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.uni.helpdesk.domain.InvalidTicketException;
import com.uni.helpdesk.domain.SlaPolicy;
import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.TicketConflictException;
import com.uni.helpdesk.domain.TicketCategory;
import com.uni.helpdesk.domain.TicketNotFoundException;
import com.uni.helpdesk.domain.TicketPriority;
import com.uni.helpdesk.domain.TicketStatus;
import com.uni.helpdesk.domain.UnauthorizedRoleException;
import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.domain.WorkingHoursCalendar;
import com.uni.helpdesk.repository.TicketRepository;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Unit tests for REQ-04 ticket classification and role checks.
 */
class TicketClassificationTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-16T10:00:00Z");
    private static final Instant CLASSIFIED_AT = Instant.parse("2026-12-16T12:00:00Z");

    private static final SlaPolicy SLA_POLICY = new SlaPolicy(new WorkingHoursCalendar());

    private Map<Long, Ticket> store;
    private int saveCalls;
    private Ticket existingTicket;
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        store = new HashMap<>();
        saveCalls = 0;
        existingTicket = Ticket.create(
                "Wi-Fi drops in Lab A-202",
                "Cannot connect to eduroam during lab session.",
                "stu-2026-041",
                CREATED_AT);
        store.put(1L, existingTicket);

        TicketRepository stubRepository = (TicketRepository) Proxy.newProxyInstance(
                TicketRepository.class.getClassLoader(),
                new Class<?>[] {TicketRepository.class},
                (proxy, method, args) -> {
                    if ("findById".equals(method.getName()) && args != null && args.length == 1) {
                        return Optional.ofNullable(store.get((Long) args[0]));
                    }
                    if ("save".equals(method.getName()) && args != null && args.length == 1) {
                        saveCalls++;
                        Ticket saved = (Ticket) args[0];
                        store.put(1L, saved);
                        return saved;
                    }
                    throw new UnsupportedOperationException("Unexpected repository call: " + method.getName());
                });

        Clock fixedClock = Clock.fixed(CLASSIFIED_AT, ZoneOffset.UTC);
        ticketService = new TicketService(
                stubRepository, fixedClock, SLA_POLICY, new WorkingHoursCalendar());
    }

    @Test
    void technicianClassifiesTicketAndUpdatesTimestamp() {
        Ticket updated = ticketService.classifyTicket(
                1L, TicketCategory.HARDWARE, TicketPriority.HIGH, 0L, UserRole.TECHNICIAN);

        assertThat(updated.getCategory()).isEqualTo(TicketCategory.HARDWARE);
        assertThat(updated.getPriority()).isEqualTo(TicketPriority.HIGH);
        assertThat(updated.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(updated.getUpdatedAt()).isEqualTo(CLASSIFIED_AT);
        assertThat(saveCalls).isEqualTo(1);
    }

    @Test
    void supervisorCanReclassifyTicket() {
        existingTicket.classify(TicketCategory.HARDWARE, TicketPriority.LOW, CREATED_AT.plusSeconds(60), SLA_POLICY);

        Ticket updated = ticketService.classifyTicket(
                1L, TicketCategory.NETWORK, TicketPriority.CRITICAL, 0L, UserRole.SUPERVISOR);

        assertThat(updated.getCategory()).isEqualTo(TicketCategory.NETWORK);
        assertThat(updated.getPriority()).isEqualTo(TicketPriority.CRITICAL);
        assertThat(updated.getUpdatedAt()).isEqualTo(CLASSIFIED_AT);
        assertThat(saveCalls).isEqualTo(1);
    }

    @Test
    void rejectsReclassificationOfClosedTicketWithoutChanges() {
        Instant firstClassification = CREATED_AT.plusSeconds(60);
        existingTicket.classify(TicketCategory.NETWORK, TicketPriority.LOW, firstClassification, SLA_POLICY);
        // Isolate the CLOSED classification guard.
        ReflectionTestUtils.setField(existingTicket, "status", TicketStatus.CLOSED);

        assertThatThrownBy(() -> ticketService.classifyTicket(
                1L, TicketCategory.HARDWARE, TicketPriority.HIGH, 0L, UserRole.TECHNICIAN))
                .isInstanceOf(TicketConflictException.class)
                .hasMessageContaining("Closed");

        assertThat(existingTicket.getStatus()).isEqualTo(TicketStatus.CLOSED);
        assertThat(existingTicket.getCategory()).isEqualTo(TicketCategory.NETWORK);
        assertThat(existingTicket.getPriority()).isEqualTo(TicketPriority.LOW);
        assertThat(existingTicket.getUpdatedAt()).isEqualTo(firstClassification);
        assertThat(saveCalls).isZero();
    }

    @Test
    void rejectsRequesterRole() {
        assertThatThrownBy(() -> ticketService.classifyTicket(
                1L, TicketCategory.SOFTWARE, TicketPriority.LOW, 0L, UserRole.REQUESTER))
                .isInstanceOf(UnauthorizedRoleException.class);

        assertThat(existingTicket.getCategory()).isNull();
        assertThat(existingTicket.getPriority()).isNull();
        assertThat(saveCalls).isZero();
    }

    @Test
    void rejectsNullCallerRole() {
        assertThatThrownBy(() -> ticketService.classifyTicket(
                1L, TicketCategory.SOFTWARE, TicketPriority.LOW, 0L, null))
                .isInstanceOf(UnauthorizedRoleException.class);

        assertThat(saveCalls).isZero();
    }

    @Test
    void rejectsNullCategory() {
        assertThatThrownBy(() -> ticketService.classifyTicket(
                1L, null, TicketPriority.MEDIUM, 0L, UserRole.TECHNICIAN))
                .isInstanceOf(InvalidTicketException.class)
                .hasMessageContaining("category");

        assertThat(saveCalls).isZero();
    }

    @Test
    void rejectsNullPriority() {
        assertThatThrownBy(() -> ticketService.classifyTicket(
                1L, TicketCategory.ACCOUNT, null, 0L, UserRole.TECHNICIAN))
                .isInstanceOf(InvalidTicketException.class)
                .hasMessageContaining("priority");

        assertThat(saveCalls).isZero();
    }

    @Test
    void rejectsUnknownTicketId() {
        assertThatThrownBy(() -> ticketService.classifyTicket(
                99L, TicketCategory.OTHER, TicketPriority.LOW, 0L, UserRole.SUPERVISOR))
                .isInstanceOf(TicketNotFoundException.class);
    }
}
