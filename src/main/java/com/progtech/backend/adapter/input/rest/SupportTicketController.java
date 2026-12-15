package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.SupportTicket.Priority;
import com.progtech.backend.core.port.input.ManageUserSupportUseCase;
import com.progtech.backend.core.port.input.ManageUserSupportUseCase.CreateTicketCommand;
import com.progtech.backend.core.port.input.ManageUserSupportUseCase.UserTicketView;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/support/tickets")
@PreAuthorize("isAuthenticated()")
public class SupportTicketController {

    private final ManageUserSupportUseCase manageUserSupportUseCase;

    public SupportTicketController(ManageUserSupportUseCase manageUserSupportUseCase) {
        this.manageUserSupportUseCase = manageUserSupportUseCase;
    }

    public record CreateTicketRequest(
            Long orderId,
            String subject,
            String message,
            String priority
    ) {}

    @PostMapping
    public ResponseEntity<UserTicketView> createTicket(
            @RequestBody CreateTicketRequest request,
            Authentication authentication
    ) {
        Priority parsedPriority = parsePriority(request != null ? request.priority() : null);
        CreateTicketCommand command = new CreateTicketCommand(
                request != null ? request.orderId() : null,
                request != null ? request.subject() : null,
                request != null ? request.message() : null,
                parsedPriority
        );

        UserTicketView created = manageUserSupportUseCase.createTicket(authentication.getName(), command);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<UserTicketView>> listMyTickets(Authentication authentication) {
        return ResponseEntity.ok(manageUserSupportUseCase.listMyTickets(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserTicketView> getMyTicketById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(manageUserSupportUseCase.getMyTicketById(authentication.getName(), id));
    }

    private Priority parsePriority(String raw) {
        if (raw == null || raw.isBlank()) {
            return Priority.MEDIUM;
        }
        return Priority.valueOf(raw.trim().toUpperCase(Locale.ROOT));
    }

    @ExceptionHandler({DomainException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, String>> handleDomainError(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }
}