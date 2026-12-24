package com.uni.helpdesk.controller;

import com.uni.helpdesk.domain.StatusChange;
import com.uni.helpdesk.domain.Ticket;
import com.uni.helpdesk.domain.UserRole;
import com.uni.helpdesk.dto.AssignTicketRequest;
import com.uni.helpdesk.dto.ClassifyTicketRequest;
import com.uni.helpdesk.dto.CreateTicketRequest;
import com.uni.helpdesk.dto.ReasonRequest;
import com.uni.helpdesk.dto.ResolveRequest;
import com.uni.helpdesk.dto.TicketResponse;
import com.uni.helpdesk.dto.VersionRequest;
import com.uni.helpdesk.service.TicketService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API controller for ticket submission and retrieval.
 */
@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(@RequestBody CreateTicketRequest request) {
        Ticket created = ticketService.createTicket(
                request.title(),
                request.description(),
                request.requesterId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @GetMapping("/{id}")
    public TicketResponse getTicket(@PathVariable Long id) {
        return toResponse(ticketService.getTicket(id));
    }

    @GetMapping
    public List<TicketResponse> listTickets() {
        return ticketService.listTickets().stream()
                .map(this::toResponse)
                .toList();
    }

    @PatchMapping("/{id}/classify")
    public TicketResponse classifyTicket(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false) UserRole callerRole,
            @RequestBody ClassifyTicketRequest request) {
        Ticket updated = ticketService.classifyTicket(
                id,
                request.category(),
                request.priority(),
                request.version(),
                callerRole);
        return toResponse(updated);
    }

    @PatchMapping("/{id}/assign")
    public TicketResponse assignTicket(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String callerId,
            @RequestHeader(value = "X-User-Role", required = false) UserRole callerRole,
            @RequestBody AssignTicketRequest request) {
        Ticket updated = ticketService.assignTicket(
                id,
                request.technicianId(),
                request.version(),
                callerId,
                callerRole);
        return toResponse(updated);
    }

    @PatchMapping("/{id}/start")
    public TicketResponse startWork(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String callerId,
            @RequestHeader(value = "X-User-Role", required = false) UserRole callerRole,
            @RequestBody VersionRequest request) {
        return toResponse(ticketService.startWork(id, request.version(), callerId, callerRole));
    }

    @PatchMapping("/{id}/hold")
    public TicketResponse hold(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String callerId,
            @RequestHeader(value = "X-User-Role", required = false) UserRole role,
            @RequestBody ReasonRequest request) {
        return toResponse(ticketService.hold(id, request.version(), callerId, role, request.reason()));
    }

    @PatchMapping("/{id}/resume")
    public TicketResponse resume(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String callerId,
            @RequestHeader(value = "X-User-Role", required = false) UserRole role,
            @RequestBody VersionRequest request) {
        return toResponse(ticketService.resume(id, request.version(), callerId, role));
    }

    @PatchMapping("/{id}/resolve")
    public TicketResponse resolve(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String callerId,
            @RequestHeader(value = "X-User-Role", required = false) UserRole role,
            @RequestBody ResolveRequest request) {
        return toResponse(ticketService.resolve(id, request.version(), callerId, role, request.resolutionNote()));
    }

    @PatchMapping("/{id}/close")
    public TicketResponse close(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String callerId,
            @RequestHeader(value = "X-User-Role", required = false) UserRole role,
            @RequestBody ReasonRequest request) {
        return toResponse(ticketService.close(id, request.version(), callerId, role, request.reason()));
    }

    @PatchMapping("/{id}/reopen")
    public TicketResponse reopen(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String callerId,
            @RequestHeader(value = "X-User-Role", required = false) UserRole role,
            @RequestBody VersionRequest request) {
        return toResponse(ticketService.reopen(id, request.version(), callerId, role));
    }

    @GetMapping("/{id}/history")
    public List<StatusChange> history(@PathVariable Long id) {
        return ticketService.history(id);
    }

    private TicketResponse toResponse(Ticket ticket) {
        return TicketResponse.from(
                ticket, ticketService.slaStateOf(ticket), ticketService.isFirstResponseLate(ticket));
    }
}
