package com.walletx.ledger.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.walletx.ledger.entity.LedgerEntry;

import java.util.UUID;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {
}
