package com.example.banking_api.dto;

import com.example.banking_api.entity.TransferEntity;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        Instant createdAt,
        String direction
) {
    public static TransactionResponse from(TransferEntity transfer, Long requestedAccountId) {
        String direction = transfer.getFromAccount().getId().equals(requestedAccountId) ? "OUTGOING" : "INCOMING";
        return new TransactionResponse(
                transfer.getId(),
                transfer.getFromAccount().getId(),
                transfer.getToAccount().getId(),
                transfer.getAmount(),
                transfer.getCreatedAt(),
                direction
        );
    }
}
