package com.wallet.dto;
import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
        String message,
        String errorCode,
        LocalDateTime timestamp,
        List<String> details
) {}

