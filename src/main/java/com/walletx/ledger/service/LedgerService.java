package com.walletx.ledger.service;


import com.walletx.ledger.dto.request.LedgerPostingRequest;
import com.walletx.ledger.entity.EntryType;
import com.walletx.ledger.entity.LedgerEntry;
import com.walletx.ledger.repository.LedgerEntryRepository;
import com.walletx.wallet.entity.LedgerAccount;
import com.walletx.wallet.repository.LedgerAccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import com.walletx.transaction.entity.Transaction;

import java.util.List;

@Service
public class LedgerService {
    public final LedgerEntryRepository ledgerEntryRepository;
    public final LedgerAccountRepository ledgerAccountRepository;

    public LedgerService(
            LedgerEntryRepository ledgerEntryRepository,
            LedgerAccountRepository ledgerAccountRepository
    ){
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.ledgerAccountRepository = ledgerAccountRepository;
    }

    @Transactional
    public void postEntries(
            Transaction transaction,
            List<LedgerPostingRequest> entries
    ){
        if(entries == null || entries.size() < 2){
            throw new IllegalArgumentException("A transaction must have at least 2 ledger entries");
        }

        long totalDebits = 0;
        long totalCredits = 0;

        for(LedgerPostingRequest entry : entries){
            if(entry.amountMinor() == null || entry.amountMinor() <= 0){
                throw new IllegalArgumentException("Ledger entry must be greater than zero");
            }

            if(entry.entryType() == EntryType.DEBIT){
                totalDebits = Math.addExact(totalDebits, entry.amountMinor());
            }
            else if (entry.entryType() == EntryType.CREDIT){
                totalCredits = Math.addExact(totalCredits, entry.amountMinor());
            }
        }

        if(totalDebits != totalCredits){
            throw new IllegalArgumentException("Total debits must equal total credits");
        }

        for(LedgerPostingRequest entry : entries){
            LedgerAccount account = ledgerAccountRepository
                    .findById(entry.ledgerAccountId())
                    .orElseThrow(() -> new IllegalArgumentException("Ledger account not found: "
                            + entry.ledgerAccountId()));

            LedgerEntry ledgerEntry = new LedgerEntry();
            ledgerEntry.setTransaction(transaction);
            ledgerEntry.setLedgerAccount(account);
            ledgerEntry.setEntryType(entry.entryType());
            ledgerEntry.setAmountMinor(entry.amountMinor());

            ledgerEntryRepository.save(ledgerEntry);
        }
    }
}
