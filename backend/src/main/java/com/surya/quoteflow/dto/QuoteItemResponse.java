package com.surya.quoteflow.dto;

import com.surya.quoteflow.domain.QuoteItem;

import java.math.BigDecimal;

public record QuoteItemResponse(
        Long id,
        String description,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
    public static QuoteItemResponse from(QuoteItem item) {
        return new QuoteItemResponse(
                item.getId(),
                item.getDescription(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.lineTotal()
        );
    }
}
