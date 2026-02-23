package com.wallet.exception;
import java.math.BigDecimal;
import java.util.UUID;

public class InsufficientFundsException extends WalletException {
    public InsufficientFundsException(UUID walletId, BigDecimal currentBalance, BigDecimal requestedAmount) {
        super(String.format("Insufficient funds. Wallet: %s, Balance: %s, Requested: %s",
                walletId, currentBalance, requestedAmount), "INSUFFICIENT_FUNDS");
    }
}
