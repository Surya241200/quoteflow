package com.surya.quoteflow.dto;

import com.surya.quoteflow.domain.QuoteStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull(message = "status is required")
        QuoteStatus status
) {
}
