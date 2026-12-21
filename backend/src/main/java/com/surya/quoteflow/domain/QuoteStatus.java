package com.surya.quoteflow.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Lifecycle of a quote.
 *
 * <pre>
 * DRAFT -> SENT -> APPROVED
 *               -> REJECTED
 *               -> EXPIRED
 * DRAFT -> EXPIRED
 * </pre>
 *
 * APPROVED, REJECTED and EXPIRED are terminal.
 */
public enum QuoteStatus {
    DRAFT,
    SENT,
    APPROVED,
    REJECTED,
    EXPIRED;

    private static final java.util.Map<QuoteStatus, Set<QuoteStatus>> ALLOWED = java.util.Map.of(
            DRAFT, EnumSet.of(SENT, EXPIRED),
            SENT, EnumSet.of(APPROVED, REJECTED, EXPIRED),
            APPROVED, EnumSet.noneOf(QuoteStatus.class),
            REJECTED, EnumSet.noneOf(QuoteStatus.class),
            EXPIRED, EnumSet.noneOf(QuoteStatus.class)
    );

    public boolean canTransitionTo(QuoteStatus target) {
        return ALLOWED.get(this).contains(target);
    }

    public Set<QuoteStatus> allowedTransitions() {
        return ALLOWED.get(this);
    }
}
