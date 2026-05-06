package com.example.banking_api.dto;

import com.example.banking_api.entity.Account;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        Long id,
        Long ownerId,
        String ownerEmail,
        BigDecimal balance,
        String currency,
        Instant createdAt,
        Long version
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getOwner().getId(),
                account.getOwner().getEmail(),
                account.getBalance(),
                account.getCurrency(),
                account.getCreatedAt(),
                account.getVersion()
        );
    }
}
