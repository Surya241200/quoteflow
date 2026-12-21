package com.surya.quoteflow.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Default publisher so the app runs with no broker. Enable Kafka with --spring.profiles.active=kafka. */
@Component
@Profile("!kafka")
public class LoggingQuoteEventPublisher implements QuoteEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LoggingQuoteEventPublisher.class);

    @Override
    public void publishStatusChanged(QuoteStatusChangedEvent event) {
        log.info("Quote {} moved {} -> {} at {}",
                event.quoteId(), event.fromStatus(), event.toStatus(), event.occurredAt());
    }
}
