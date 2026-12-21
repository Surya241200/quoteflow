package com.surya.quoteflow.dto;

import com.surya.quoteflow.domain.Quote;
import com.surya.quoteflow.domain.QuoteStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record QuoteResponse(
        Long id,
        String customerName,
        String customerEmail,
        QuoteStatus status,
        List<QuoteItemResponse> items,
        BigDecimal total,
        Instant createdAt,
        Instant updatedAt
) {
    public static QuoteResponse from(Quote quote) {
        return new QuoteResponse(
                quote.getId(),
                quote.getCustomerName(),
                quote.getCustomerEmail(),
                quote.getStatus(),
                quote.getItems().stream().map(QuoteItemResponse::from).toList(),
                quote.total(),
                quote.getCreatedAt(),
                quote.getUpdatedAt()
        );
    }
}
