package com.sporty.betting.controller;

import com.sporty.betting.kafka.EventOutcomeProducer;
import com.sporty.betting.model.Bet;
import com.sporty.betting.model.EventOutcome;
import com.sporty.betting.repository.BetRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class EventOutcomeController {

    private final EventOutcomeProducer eventOutcomeProducer;
    private final BetRepository betRepository;

    public EventOutcomeController(EventOutcomeProducer eventOutcomeProducer, BetRepository betRepository) {
        this.eventOutcomeProducer = eventOutcomeProducer;
        this.betRepository = betRepository;
    }

    @PostMapping("/event-outcomes")
    public ResponseEntity<Map<String, String>> publishEventOutcome(
            @Valid @RequestBody EventOutcome outcome) {

        eventOutcomeProducer.publish(outcome);

        return ResponseEntity.accepted().body(Map.of(
                "status",  "accepted",
                "message", "Event outcome for eventId='" + outcome.getEventId() + "' published to Kafka.",
                "eventId", outcome.getEventId()
        ));
    }

    @GetMapping("/bets")
    public ResponseEntity<List<Bet>> getAllBets() {
        return ResponseEntity.ok(betRepository.findAll());
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
