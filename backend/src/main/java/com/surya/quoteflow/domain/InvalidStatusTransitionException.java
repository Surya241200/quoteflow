package com.surya.quoteflow.domain;

public class InvalidStatusTransitionException extends RuntimeException {

    private final QuoteStatus from;
    private final QuoteStatus to;

    public InvalidStatusTransitionException(QuoteStatus from, QuoteStatus to) {
        super("Cannot move a quote from " + from + " to " + to
                + ". Allowed transitions from " + from + ": " + from.allowedTransitions());
        this.from = from;
        this.to = to;
    }

    public QuoteStatus getFrom() {
        return from;
    }

    public QuoteStatus getTo() {
        return to;
    }
}
