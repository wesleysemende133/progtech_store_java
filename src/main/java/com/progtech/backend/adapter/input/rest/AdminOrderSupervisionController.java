package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.port.input.SuperviseAdminOrdersUseCase;
import com.progtech.backend.core.port.input.SuperviseAdminOrdersUseCase.AdminOrderView;
import com.progtech.backend.core.port.input.SuperviseAdminOrdersUseCase.PayoutOverview;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderSupervisionController {

    private final SuperviseAdminOrdersUseCase superviseAdminOrdersUseCase;

    public AdminOrderSupervisionController(SuperviseAdminOrdersUseCase superviseAdminOrdersUseCase) {
        this.superviseAdminOrdersUseCase = superviseAdminOrdersUseCase;
    }

    @GetMapping("/orders")
    public ResponseEntity<List<AdminOrderView>> listOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long customerId
    ) {
        return ResponseEntity.ok(superviseAdminOrdersUseCase.listOrders(status, customerId));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<AdminOrderView> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(superviseAdminOrdersUseCase.getOrderById(id));
    }

    @PostMapping("/orders/{id}/cancel")
    public ResponseEntity<AdminOrderView> cancelOrder(@PathVariable Long id) {
        return ResponseEntity.ok(superviseAdminOrdersUseCase.cancelOrderAdministratively(id));
    }

    @GetMapping("/payouts/overview")
    public ResponseEntity<PayoutOverview> getPayoutOverview(
            @RequestParam(required = false) String status
    ) {
        return ResponseEntity.ok(superviseAdminOrdersUseCase.getPayoutOverview(status));
    }

    @ExceptionHandler({DomainException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, String>> handleDomainError(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }
}