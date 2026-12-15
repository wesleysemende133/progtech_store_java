package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.LedgerAccount;
import com.progtech.backend.core.domain.LedgerEntry;
import com.progtech.backend.core.port.input.LedgerUseCase;
import com.progtech.backend.core.port.output.LedgerRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SystemWalletServiceTest {

    @Mock
    private LedgerUseCase ledgerUseCase;

    @Mock
    private LedgerRepositoryPort ledgerRepository;

    private SystemWalletService service;

    @BeforeEach
    void setUp() {
        service = new SystemWalletService(ledgerUseCase, ledgerRepository);
    }

    @Test
    void getCashCents_returnsPlatformCashBalance() {
        when(ledgerUseCase.getBalanceCents(LedgerAccount.PLATFORM_CASH)).thenReturn(5000L);

        assertEquals(5000L, service.getCashCents());
    }

    @Test
    void getCommissionCents_returnsPlatformCommissionBalance() {
        when(ledgerUseCase.getBalanceCents(LedgerAccount.PLATFORM_COMMISSION)).thenReturn(1500L);

        assertEquals(1500L, service.getCommissionCents());
    }

    @Test
    void getTotalSellerPayable_sumsAllSellerPayableAccounts() {
        List<LedgerEntry> entries = List.of(
                new LedgerEntry(1L, "seller:payable:1", -850L, "Venda 1", 1L, Instant.now()),
                new LedgerEntry(2L, "seller:payable:2", -1500L, "Venda 2", 2L, Instant.now()),
                new LedgerEntry(3L, "platform:cash", 5000L, "Caixa", null, Instant.now())
        );
        when(ledgerRepository.findAll()).thenReturn(entries);

        long result = service.getTotalSellerPayableCents();

        assertEquals(-2350L, result); // -850 + -1500
    }

    @Test
    void getTotalCourierPayable_sumsAllCourierPayableAccounts() {
        List<LedgerEntry> entries = List.of(
                new LedgerEntry(1L, "courier:payable:7", -100L, "Entrega 1", 1L, Instant.now()),
                new LedgerEntry(2L, "courier:payable:8", -200L, "Entrega 2", 2L, Instant.now()),
                new LedgerEntry(3L, "platform:cash", 5000L, "Caixa", null, Instant.now())
        );
        when(ledgerRepository.findAll()).thenReturn(entries);

        long result = service.getTotalCourierPayableCents();

        assertEquals(-300L, result); // -100 + -200
    }

    @Test
    void getNetBalance_returnsCashMinusPayables() {
        when(ledgerUseCase.getBalanceCents(LedgerAccount.PLATFORM_CASH)).thenReturn(1000L);
        List<LedgerEntry> entries = List.of(
                new LedgerEntry(1L, "seller:payable:1", -850L, "Venda 1", 1L, Instant.now()),
                new LedgerEntry(2L, "courier:payable:7", -100L, "Entrega 1", 1L, Instant.now())
        );
        when(ledgerRepository.findAll()).thenReturn(entries);

        long net = service.getNetBalanceCents();

        // cash (1000) + seller payable (-850) + courier payable (-100) = 50
        assertEquals(50L, net);
    }
}
