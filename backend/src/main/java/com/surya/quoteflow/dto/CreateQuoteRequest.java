package com.surya.quoteflow.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateQuoteRequest(
        @NotBlank(message = "customerName is required")
        @Size(max = 160)
        String customerName,

        @Email(message = "customerEmail must be a valid email address")
        @Size(max = 200)
        String customerEmail,

        @NotEmpty(message = "A quote needs at least one line item")
        @Valid
        List<QuoteItemRequest> items
) {
}
