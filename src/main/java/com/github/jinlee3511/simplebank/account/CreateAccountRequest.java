package com.github.jinlee3511.simplebank.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
        @NotNull
        @Positive
        Long customerId,

        @NotNull
        Currency currency
) {}
