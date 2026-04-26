package com.sporty.betting.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sporty.betting.model.BetSettlement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MockBetSettlementProducer implements BetSettlementProducer {

    private static final Logger log = LoggerFactory.getLogger(MockBetSettlementProducer.class);
    private static final String TOPIC = "bet-settlements";

    private final ObjectMapper objectMapper;

    public MockBetSettlementProducer() {
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public void send(BetSettlement settlement) {
        try {
            String payload = objectMapper.writeValueAsString(settlement);
            log.info("[RocketMQ MOCK] -> topic='{}' | payload={}", TOPIC, payload);
        } catch (JsonProcessingException e) {
            log.error("[RocketMQ MOCK] Failed to serialise BetSettlement for betId='{}': {}",
                    settlement.getBetId(), e.getMessage());
        }
    }
}
