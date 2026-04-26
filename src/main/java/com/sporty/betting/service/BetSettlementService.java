package com.sporty.betting.service;

import com.sporty.betting.messaging.BetSettlementProducer;
import com.sporty.betting.model.Bet;
import com.sporty.betting.model.BetSettlement;
import com.sporty.betting.model.EventOutcome;
import com.sporty.betting.repository.BetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BetSettlementService {

    private static final Logger log = LoggerFactory.getLogger(BetSettlementService.class);

    private final BetRepository betRepository;
    private final BetSettlementProducer betSettlementProducer;

    public BetSettlementService(BetRepository betRepository, BetSettlementProducer betSettlementProducer) {
        this.betRepository = betRepository;
        this.betSettlementProducer = betSettlementProducer;
    }

    @Transactional
    public void settleByEventOutcome(EventOutcome outcome) {
        log.info("Processing settlement for eventId='{}', winner='{}'",
                outcome.getEventId(), outcome.getEventWinnerId());

        List<Bet> pendingBets = betRepository.findByEventIdAndStatus(
                outcome.getEventId(), Bet.BetStatus.PENDING);

        if (pendingBets.isEmpty()) {
            log.warn("No pending bets found for eventId='{}'. Nothing to settle.", outcome.getEventId());
            return;
        }

        log.info("Found {} pending bet(s) to settle for eventId='{}'", pendingBets.size(), outcome.getEventId());

        for (Bet bet : pendingBets) {
            bet.setStatus(Bet.BetStatus.SETTLED);
            betRepository.save(bet);

            BetSettlement settlement = new BetSettlement(bet, outcome);
            betSettlementProducer.send(settlement);

            log.info("Settled betId='{}' for userId='{}' | won={} | amount={}",
                    bet.getBetId(), bet.getUserId(), settlement.isWon(), bet.getBetAmount());
        }

        log.info("Settlement complete for eventId='{}'. Settled {} bet(s).",
                outcome.getEventId(), pendingBets.size());
    }
}
