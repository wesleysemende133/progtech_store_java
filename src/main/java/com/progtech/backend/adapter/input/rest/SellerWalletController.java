package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.LedgerEntry;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.port.input.SellerWalletUseCase;
import com.progtech.backend.core.port.output.UserRepositoryPort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/seller/wallet")
@PreAuthorize("hasRole('SELLER')")
public class SellerWalletController {

    private final SellerWalletUseCase sellerWalletUseCase;
    private final UserRepositoryPort userRepositoryPort;

    public SellerWalletController(SellerWalletUseCase sellerWalletUseCase,
                                  UserRepositoryPort userRepositoryPort) {
        this.sellerWalletUseCase = sellerWalletUseCase;
        this.userRepositoryPort = userRepositoryPort;
    }

    @GetMapping
    public ResponseEntity<SellerWalletDTO> getWallet(Authentication auth) {
        User seller = userRepositoryPort.findUserByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Vendedor não encontrado"));

        long availableCents = sellerWalletUseCase.getAvailableCents(seller.getId());
        List<LedgerEntry> history = sellerWalletUseCase.getHistory(seller.getId());

        List<WalletTransactionDTO> transactions = history.stream()
                .map(e -> new WalletTransactionDTO(
                        e.getId(),
                        e.getOrderId(),
                        e.getDescription(),
                        Math.abs(e.getAmountCents()),
                        e.isCredit() ? "CREDIT" : "DEBIT",
                        e.getCreatedAt().toString()
                ))
                .toList();

        return ResponseEntity.ok(new SellerWalletDTO(
                availableCents,
                0L,           // pendingCents (não temos escrow — 0)
                availableCents,
                transactions
        ));
    }

    public record SellerWalletDTO(
            long availableCents,
            long pendingCents,
            long totalCents,
            List<WalletTransactionDTO> transactions
    ) {}

    public record WalletTransactionDTO(
            Long id,
            Long orderId,
            String description,
            long amountCents,
            String type,
            String createdAt
    ) {}
}
