
package com.walletx.wallet.repository;

import com.walletx.wallet.entity.LedgerAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.Optional;

public interface LedgerAccountRepository
        extends JpaRepository<LedgerAccount, UUID> {

    //allows us to retrieve system clearing account whenever we need it.
    Optional<LedgerAccount> findByAccountTypeAndCurrency(
            String accountType,
            String currency
    );
}
