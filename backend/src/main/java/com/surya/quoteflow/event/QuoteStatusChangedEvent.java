package com.surya.quoteflow.event;

import com.surya.quoteflow.domain.QuoteStatus;

import java.time.Instant;

/** Published whenever a quote moves through its workflow. */
public record QuoteStatusChangedEvent(
        Long quoteId,
        QuoteStatus fromStatus,
        QuoteStatus toStatus,
        Instant occurredAt
) {
}
