package com.example.banking_api.event;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferCompletedEvent(
        Long transferId,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        Instant createdAt
) {
}
