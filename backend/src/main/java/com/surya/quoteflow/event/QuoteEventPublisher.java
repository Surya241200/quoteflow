package com.surya.quoteflow.event;

/**
 * Port for publishing quote events. The default implementation logs;
 * activating the {@code kafka} Spring profile swaps in Kafka publishing
 * without touching the service layer.
 */
public interface QuoteEventPublisher {

    void publishStatusChanged(QuoteStatusChangedEvent event);
}
