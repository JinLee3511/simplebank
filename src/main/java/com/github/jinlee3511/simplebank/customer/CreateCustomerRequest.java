package com.github.jinlee3511.simplebank.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(

    @Email
    @NotBlank // rejects null, empty and whitespace-only
    @Size(max = 254)
    String email,

    @NotBlank
    @Size(max = 100)
    String name
) {}
