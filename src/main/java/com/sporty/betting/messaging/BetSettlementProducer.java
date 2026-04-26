package com.sporty.betting.messaging;

import com.sporty.betting.model.BetSettlement;

public interface BetSettlementProducer {

    void send(BetSettlement settlement);
}
