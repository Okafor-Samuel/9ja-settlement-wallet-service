package com.fintech.wallet.walletservice.repository;

import com.fintech.wallet.walletservice.model.entity.Transaction;
import com.fintech.wallet.walletservice.model.entity.Wallet;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    // Lock the row for update to ensure atomic balance changes
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.id = :id")
    Optional<Wallet> findByIdForUpdate(Long id);

    Optional<Wallet> findByAccountNumber(String accountNumber);
}

