package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.LedgerEntry;
import com.progtech.backend.core.port.input.SystemWalletUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/system-wallet")
@PreAuthorize("hasRole('ADMIN')")
public class SystemWalletController {

    private final SystemWalletUseCase systemWalletUseCase;

    public SystemWalletController(SystemWalletUseCase systemWalletUseCase) {
        this.systemWalletUseCase = systemWalletUseCase;
    }

    @GetMapping
    public ResponseEntity<SystemWalletDTO> getWallet() {
        long cash = systemWalletUseCase.getCashCents();
        long commission = systemWalletUseCase.getCommissionCents();
        long sellerPayable = systemWalletUseCase.getTotalSellerPayableCents();
        long courierPayable = systemWalletUseCase.getTotalCourierPayableCents();
        long net = systemWalletUseCase.getNetBalanceCents();

        List<LedgerEntry> cashHistory = systemWalletUseCase.getCashHistory();
        List<LedgerEntry> commissionHistory = systemWalletUseCase.getCommissionHistory();

        List<WalletEntryDTO> cashTransactions = cashHistory.stream()
                .map(WalletEntryDTO::fromDomain)
                .toList();
        List<WalletEntryDTO> commissionTransactions = commissionHistory.stream()
                .map(WalletEntryDTO::fromDomain)
                .toList();

        return ResponseEntity.ok(new SystemWalletDTO(
                cash, commission,
                Math.abs(sellerPayable),   // valor absoluto (positivo = a plataforma deve)
                Math.abs(courierPayable),
                net,
                cashTransactions,
                commissionTransactions
        ));
    }

    public record SystemWalletDTO(
            long cashCents,
            long commissionCents,
            long sellerPayableCents,
            long courierPayableCents,
            long netBalanceCents,
            List<WalletEntryDTO> cashHistory,
            List<WalletEntryDTO> commissionHistory
    ) {}

    public record WalletEntryDTO(
            Long id,
            Long orderId,
            String accountId,
            String description,
            long amountCents,
            String type,
            String createdAt
    ) {
        public static WalletEntryDTO fromDomain(LedgerEntry e) {
            return new WalletEntryDTO(
                    e.getId(),
                    e.getOrderId(),
                    e.getAccountId(),
                    e.getDescription(),
                    Math.abs(e.getAmountCents()),
                    e.isDebit() ? "DEBIT" : "CREDIT",
                    e.getCreatedAt().toString()
            );
        }
    }
}
