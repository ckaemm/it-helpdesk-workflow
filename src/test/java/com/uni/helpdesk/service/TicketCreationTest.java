package com.uni.helpdesk.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.uni.helpdesk.domain.InvalidTicketException;
import com.uni.helpdesk.domain.SlaPolicy;
import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.TicketStatus;
import com.uni.helpdesk.domain.WorkingHoursCalendar;
import com.uni.helpdesk.repository.TicketRepository;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Unit tests for REQ-01 ticket creation rules using a controlled Clock.
 */
class TicketCreationTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-12-16T10:00:00Z");

    private List<Ticket> savedTickets;
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        savedTickets = new ArrayList<>();
        TicketRepository stubRepository = (TicketRepository) Proxy.newProxyInstance(
                TicketRepository.class.getClassLoader(),
                new Class<?>[] {TicketRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName()) && args != null && args.length == 1) {
                        Ticket ticket = (Ticket) args[0];
                        savedTickets.add(ticket);
                        return ticket;
                    }
                    throw new UnsupportedOperationException("Unexpected repository call: " + method.getName());
                });

        Clock fixedClock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
        ticketService = new TicketService(
                stubRepository, fixedClock, new SlaPolicy(new WorkingHoursCalendar()), new WorkingHoursCalendar());
    }

    @Test
    void createsTicketWithNewStatusAndFixedClockTimestamp() {
        Ticket created = ticketService.createTicket(
                "  Projector failure in Lab B-104  ",
                "  HDMI signal is missing before 14:00 lecture.  ",
                "  stu-2026-041  ");

        assertThat(created.getTitle()).isEqualTo("Projector failure in Lab B-104");
        assertThat(created.getDescription()).isEqualTo("HDMI signal is missing before 14:00 lecture.");
        assertThat(created.getRequesterId()).isEqualTo("stu-2026-041");
        assertThat(created.getStatus()).isEqualTo(TicketStatus.NEW);
        assertThat(created.getCreatedAt()).isEqualTo(FIXED_NOW);
        assertThat(created.getUpdatedAt()).isEqualTo(FIXED_NOW);
        assertThat(created.getAssigneeId()).isNull();
        assertThat(savedTickets).hasSize(1);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void rejectsNullOrBlankTitle(String invalidTitle) {
        assertThatThrownBy(() -> ticketService.createTicket(invalidTitle, "Valid description", "stu-01"))
                .isInstanceOf(InvalidTicketException.class)
                .hasMessageContaining("title");

        assertThat(savedTickets).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void rejectsNullOrBlankDescription(String invalidDescription) {
        assertThatThrownBy(() -> ticketService.createTicket("Valid title", invalidDescription, "stu-01"))
                .isInstanceOf(InvalidTicketException.class)
                .hasMessageContaining("description");

        assertThat(savedTickets).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\n"})
    void rejectsNullOrBlankRequesterId(String invalidRequesterId) {
        assertThatThrownBy(() -> ticketService.createTicket("Valid title", "Valid description", invalidRequesterId))
                .isInstanceOf(InvalidTicketException.class)
                .hasMessageContaining("requesterId");

        assertThat(savedTickets).isEmpty();
    }

    @Test
    void acceptsFieldsAtExactMaximumLengths() {
        String maxTitle = "t".repeat(Ticket.MAX_TITLE_LENGTH);
        String maxDescription = "d".repeat(Ticket.MAX_DESCRIPTION_LENGTH);
        String maxRequesterId = "r".repeat(Ticket.MAX_REQUESTER_ID_LENGTH);

        Ticket created = ticketService.createTicket(maxTitle, maxDescription, maxRequesterId);

        assertThat(created.getTitle()).hasSize(Ticket.MAX_TITLE_LENGTH);
        assertThat(created.getDescription()).hasSize(Ticket.MAX_DESCRIPTION_LENGTH);
        assertThat(created.getRequesterId()).hasSize(Ticket.MAX_REQUESTER_ID_LENGTH);
        assertThat(savedTickets).hasSize(1);
    }

    @Test
    void rejectsTitleExceedingMaxLength() {
        String oversizedTitle = "t".repeat(Ticket.MAX_TITLE_LENGTH + 1);

        assertThatThrownBy(() -> ticketService.createTicket(oversizedTitle, "Valid description", "stu-01"))
                .isInstanceOf(InvalidTicketException.class)
                .hasMessageContaining("200");

        assertThat(savedTickets).isEmpty();
    }

    @Test
    void rejectsDescriptionExceedingMaxLength() {
        String oversizedDescription = "d".repeat(Ticket.MAX_DESCRIPTION_LENGTH + 1);

        assertThatThrownBy(() -> ticketService.createTicket("Valid title", oversizedDescription, "stu-01"))
                .isInstanceOf(InvalidTicketException.class)
                .hasMessageContaining("2000");

        assertThat(savedTickets).isEmpty();
    }

    @Test
    void rejectsRequesterIdExceedingMaxLength() {
        String oversizedRequesterId = "r".repeat(Ticket.MAX_REQUESTER_ID_LENGTH + 1);

        assertThatThrownBy(() -> ticketService.createTicket("Valid title", "Valid description", oversizedRequesterId))
                .isInstanceOf(InvalidTicketException.class)
                .hasMessageContaining("100");

        assertThat(savedTickets).isEmpty();
    }
}
