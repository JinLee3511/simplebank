package com.github.jinlee3511.simplebank.account;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        // Validation Annotations won't take effect in Response DTO.
        // It only works with @Valid annotation
        // Response is managed by developer, so safe to trust
        Long id,

        // Return customer_id not customer itself
        // -> LAZY customer can fail during JSON conversion in the controller (transaction already closed)
        // -> unnecessary private info leak (customer email)
        // -> if customer gets account field -> infinite json loop
        Long customerId,
        BigDecimal balance,
        Currency currency,
        Instant createdAt,
        Instant updatedAt
) {
    public static AccountResponse from(Account account) {
        // No SELECT here: the lazy customer proxy already holds its id
        return new AccountResponse(account.getId(), account.getCustomer().getId(),
                account.getBalance(), account.getCurrency(),
                account.getCreatedAt(), account.getUpdatedAt());
    }
}
