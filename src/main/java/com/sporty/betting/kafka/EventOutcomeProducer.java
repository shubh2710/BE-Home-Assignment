package com.sporty.betting.kafka;

import com.sporty.betting.model.EventOutcome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class EventOutcomeProducer {

    private static final Logger log = LoggerFactory.getLogger(EventOutcomeProducer.class);

    private final KafkaTemplate<String, EventOutcome> kafkaTemplate;

    @Value("${app.kafka.topics.event-outcomes}")
    private String eventOutcomesTopic;

    public EventOutcomeProducer(KafkaTemplate<String, EventOutcome> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(EventOutcome outcome) {
        log.info("Publishing event outcome to topic '{}': {}", eventOutcomesTopic, outcome);

        CompletableFuture<SendResult<String, EventOutcome>> future =
                kafkaTemplate.send(eventOutcomesTopic, outcome.getEventId(), outcome);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish event outcome for eventId='{}': {}",
                        outcome.getEventId(), ex.getMessage());
            } else {
                log.info("Event outcome published successfully for eventId='{}' | partition={} offset={}",
                        outcome.getEventId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
