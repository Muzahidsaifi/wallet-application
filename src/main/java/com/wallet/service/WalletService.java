package com.wallet.service;

import com.wallet.dto.WalletRequest;
import com.wallet.dto.WalletResponse;
import com.wallet.entity.Wallet;
import com.wallet.exception.InsufficientFundsException;
import com.wallet.exception.WalletNotFoundException;
import com.wallet.repository.WalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class WalletService {

    private static final Logger log = LoggerFactory.getLogger(WalletService.class);
    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    /**
     * Process deposit or withdraw with strong consistency
     * SERIALIZABLE = safe for high concurrency
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public WalletResponse processTransaction(WalletRequest request) {
        log.info("Processing transaction for wallet {}: {}", request.walletId(), request.operationType());

        // Try locking wallet row
        Wallet wallet = walletRepository.findByWalletIdForUpdate(request.walletId())
                .orElseGet(() -> {
                    // Auto-create wallet on first DEPOSIT
                    if ("DEPOSIT".equalsIgnoreCase(request.operationType())) {
                        log.info("Auto-creating wallet: {}", request.walletId());
                        return new Wallet(request.walletId());
                    }
                    throw new WalletNotFoundException(request.walletId());
                });

        BigDecimal newBalance;

        switch (request.operationType()) {
            case "DEPOSIT" -> newBalance = wallet.getBalance().add(request.amount());

            case "WITHDRAW" -> {
                BigDecimal newBal = wallet.getBalance().subtract(request.amount());
                if (newBal.compareTo(BigDecimal.ZERO) < 0) {
                    throw new InsufficientFundsException(
                            wallet.getWalletId(),
                            wallet.getBalance(),
                            request.amount());
                }
                newBalance = newBal;
            }

            default -> throw new IllegalArgumentException("Invalid operation type: " + request.operationType());
        }

        wallet.setBalance(newBalance);

        // save + flush = immediate DB sync
        walletRepository.saveAndFlush(wallet);

        log.info("Transaction completed for wallet {}: new balance {}", request.walletId(), newBalance);

        return new WalletResponse(wallet.getWalletId(), wallet.getBalance());
    }

    /**
     * Get wallet balance
     */
    @Transactional(readOnly = true)
    public WalletResponse getBalance(UUID walletId) {
        Wallet wallet = walletRepository.findByWalletId(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));

        return new WalletResponse(wallet.getWalletId(), wallet.getBalance());
    }
}