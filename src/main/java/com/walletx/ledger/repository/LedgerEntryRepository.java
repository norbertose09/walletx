package com.walletx.ledger.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.walletx.ledger.entity.LedgerEntry;

import java.util.List;
import java.util.UUID;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {
    List<LedgerEntry> findByTransactionId(UUID transactionId); //retrieves all entries (debit and credit) belonging to a particular transaction
    List<LedgerEntry> findByLedgerAccountId(UUID ledgerAccountId); //retrieves all entries belonging to a particular ledger account
}
