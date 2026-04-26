package com.sporty.betting.kafka;

import com.sporty.betting.model.EventOutcome;
import com.sporty.betting.service.BetSettlementService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class EventOutcomeConsumer {

    private static final Logger log = LoggerFactory.getLogger(EventOutcomeConsumer.class);

    private final BetSettlementService betSettlementService;

    public EventOutcomeConsumer(BetSettlementService betSettlementService) {
        this.betSettlementService = betSettlementService;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.event-outcomes}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onEventOutcome(ConsumerRecord<String, EventOutcome> record, Acknowledgment acknowledgment) {
        EventOutcome outcome = record.value();
        log.info("Received event outcome from Kafka | topic='{}' partition={} offset={} | payload={}",
                record.topic(), record.partition(), record.offset(), outcome);

        try {
            betSettlementService.settleByEventOutcome(outcome);
            acknowledgment.acknowledge();
            log.info("Event outcome processed and acknowledged for eventId='{}'", outcome.getEventId());
        } catch (Exception ex) {
            log.error("Error processing event outcome for eventId='{}': {}",
                    outcome.getEventId(), ex.getMessage(), ex);
        }
    }
}
