package com.github.jinlee3511.simplebank.account;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateAccountRequest(
        @NotNull
        @Positive
        Long customerId,

        @NotNull
        Currency currency
) {}
