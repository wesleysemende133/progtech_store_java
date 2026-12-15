package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.LedgerAccount;
import com.progtech.backend.core.domain.LedgerTransaction;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.port.input.PayoutUseCase;
import com.progtech.backend.core.port.output.UserRepositoryPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payouts")
public class PayoutController {

    private final PayoutUseCase payoutUseCase;
    private final UserRepositoryPort userRepositoryPort;

    public PayoutController(PayoutUseCase payoutUseCase,
                            UserRepositoryPort userRepositoryPort) {
        this.payoutUseCase = payoutUseCase;
        this.userRepositoryPort = userRepositoryPort;
    }

    /**
     * O estafeta/vendedor pede o levantamento do saldo.
     * Só pode levantar do seu próprio saldo (verifica pelo email do token).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('SELLER', 'DELIVERY')")
    public ResponseEntity<PayoutResponseDTO> requestPayout(
            @RequestBody PayoutRequest request,
            Authentication auth) {
        User user = userRepositoryPort.findUserByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Utilizador não encontrado"));

        String accountId;
        if ("ROLE_SELLER".equals(user.getRole().name())) {
            accountId = LedgerAccount.sellerPayable(user.getId());
        } else if ("ROLE_DELIVERY".equals(user.getRole().name())) {
            accountId = LedgerAccount.courierPayable(user.getId());
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        LedgerTransaction tx = payoutUseCase.payout(
                accountId,
                request.amountCents(),
                "Payout " + user.getRole().name() + " #" + user.getId()
        );

        return ResponseEntity.ok(new PayoutResponseDTO(
                tx.getDescription(),
                request.amountCents(),
                tx.getCreatedAt().toString()
        ));
    }

    public record PayoutRequest(long amountCents) {}

    public record PayoutResponseDTO(
            String description,
            long amountCents,
            String createdAt
    ) {}
}
