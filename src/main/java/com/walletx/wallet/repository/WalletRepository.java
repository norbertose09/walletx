package com.walletx.wallet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.walletx.wallet.entity.Wallet;
import java.util.Optional;
import java.util.UUID;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {
    Optional<Wallet> findByUserIdAndCurrency(UUID userId, String currency);
}
