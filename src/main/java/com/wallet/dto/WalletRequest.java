package com.wallet.dto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletRequest(
        @NotNull(message = "walletId is required")
        UUID walletId,

        @NotNull(message = "operationType is required")
        @Pattern(regexp = "DEPOSIT|WITHDRAW", message = "operationType must be DEPOSIT or WITHDRAW")
        String operationType,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount must be greater than 0")
        BigDecimal amount
) {}
