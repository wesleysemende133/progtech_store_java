package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.SupportTicket.Priority;
import com.progtech.backend.core.domain.SupportTicket.Status;
import com.progtech.backend.core.port.input.ManageAdminSupportUseCase;
import com.progtech.backend.core.port.input.ManageAdminSupportUseCase.SupportTicketView;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/support/tickets")
@PreAuthorize("hasRole('ADMIN')")
public class AdminSupportController {

    private final ManageAdminSupportUseCase manageAdminSupportUseCase;

    public AdminSupportController(ManageAdminSupportUseCase manageAdminSupportUseCase) {
        this.manageAdminSupportUseCase = manageAdminSupportUseCase;
    }

    public record UpdateTicketRequest(String status, String response) {}

    @GetMapping
    public ResponseEntity<List<SupportTicketView>> listTickets(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Long orderId
    ) {
        Status parsedStatus = parseStatus(status);
        Priority parsedPriority = parsePriority(priority);
        return ResponseEntity.ok(manageAdminSupportUseCase.listTickets(parsedStatus, parsedPriority, orderId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupportTicketView> getTicketById(@PathVariable Long id) {
        return ResponseEntity.ok(manageAdminSupportUseCase.getTicketById(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SupportTicketView> updateTicket(
            @PathVariable Long id,
            @RequestBody UpdateTicketRequest request
    ) {
        Status parsedStatus = (request != null && request.status() != null && !request.status().isBlank())
                ? parseStatus(request.status())
                : null;
        String responseText = request != null ? request.response() : null;
        return ResponseEntity.ok(
                manageAdminSupportUseCase.replyAndUpdateTicket(id, parsedStatus, responseText)
        );
    }

    private Status parseStatus(String raw) {
        if (raw == null || raw.isBlank()) return null;
        return Status.valueOf(raw.trim().toUpperCase(Locale.ROOT));
    }

    private Priority parsePriority(String raw) {
        if (raw == null || raw.isBlank()) return null;
        return Priority.valueOf(raw.trim().toUpperCase(Locale.ROOT));
    }

    @ExceptionHandler({DomainException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String,String>> handleDomainError(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }
}