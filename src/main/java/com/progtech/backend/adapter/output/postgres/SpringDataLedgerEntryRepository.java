package com.progtech.backend.adapter.output.postgres;

import com.progtech.backend.adapter.output.postgres.entity.LedgerEntryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataLedgerEntryRepository extends JpaRepository<LedgerEntryJpaEntity, Long> {

    List<LedgerEntryJpaEntity> findByAccountId(String accountId);

    List<LedgerEntryJpaEntity> findByAccountIdOrderByCreatedAtDesc(String accountId);

    @Query("SELECT COALESCE(SUM(e.amountCents), 0) FROM LedgerEntryJpaEntity e WHERE e.accountId = :accountId")
    long sumAmountByAccountId(@Param("accountId") String accountId);
}
