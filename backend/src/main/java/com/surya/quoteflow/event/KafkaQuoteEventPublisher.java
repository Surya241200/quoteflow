package com.surya.quoteflow.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes quote status changes to Kafka so downstream services
 * (notifications, reporting, CRM sync) can react without polling.
 * Active only under the {@code kafka} profile.
 */
@Component
@Profile("kafka")
public class KafkaQuoteEventPublisher implements QuoteEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaQuoteEventPublisher.class);

    private final KafkaTemplate<String, QuoteStatusChangedEvent> kafkaTemplate;
    private final String topic;

    public KafkaQuoteEventPublisher(KafkaTemplate<String, QuoteStatusChangedEvent> kafkaTemplate,
                                    @Value("${quoteflow.kafka.topic:quote-status-changed}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void publishStatusChanged(QuoteStatusChangedEvent event) {
        // Key by quote id so events for one quote stay ordered within a partition.
        kafkaTemplate.send(topic, String.valueOf(event.quoteId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish {} to {}", event, topic, ex);
                    } else {
                        log.debug("Published {} to {} partition {}",
                                event, topic, result.getRecordMetadata().partition());
                    }
                });
    }
}
