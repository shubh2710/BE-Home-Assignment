package com.sporty.betting.model;

import java.math.BigDecimal;
import java.time.Instant;

public class BetSettlement {

    private String betId;
    private String userId;
    private String eventId;
    private String eventName;
    private String eventMarketId;
    private String actualWinnerId;
    private String selectedWinnerId;
    private BigDecimal betAmount;
    private boolean won;
    private Instant settledAt;

    public BetSettlement() {}

    public BetSettlement(Bet bet, EventOutcome outcome) {
        this.betId = bet.getBetId();
        this.userId = bet.getUserId();
        this.eventId = bet.getEventId();
        this.eventName = outcome.getEventName();
        this.eventMarketId = bet.getEventMarketId();
        this.actualWinnerId = outcome.getEventWinnerId();
        this.selectedWinnerId = bet.getSelectedWinnerId();
        this.betAmount = bet.getBetAmount();
        this.won = outcome.getEventWinnerId().equals(bet.getSelectedWinnerId());
        this.settledAt = Instant.now();
    }

    public String getBetId() { return betId; }
    public void setBetId(String betId) { this.betId = betId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    public String getEventMarketId() { return eventMarketId; }
    public void setEventMarketId(String eventMarketId) { this.eventMarketId = eventMarketId; }

    public String getActualWinnerId() { return actualWinnerId; }
    public void setActualWinnerId(String actualWinnerId) { this.actualWinnerId = actualWinnerId; }

    public String getSelectedWinnerId() { return selectedWinnerId; }
    public void setSelectedWinnerId(String selectedWinnerId) { this.selectedWinnerId = selectedWinnerId; }

    public BigDecimal getBetAmount() { return betAmount; }
    public void setBetAmount(BigDecimal betAmount) { this.betAmount = betAmount; }

    public boolean isWon() { return won; }
    public void setWon(boolean won) { this.won = won; }

    public Instant getSettledAt() { return settledAt; }
    public void setSettledAt(Instant settledAt) { this.settledAt = settledAt; }

    @Override
    public String toString() {
        return "BetSettlement{betId='" + betId + "', userId='" + userId + "', eventId='" + eventId +
               "', eventName='" + eventName + "', eventMarketId='" + eventMarketId +
               "', actualWinnerId='" + actualWinnerId + "', selectedWinnerId='" + selectedWinnerId +
               "', betAmount=" + betAmount + ", won=" + won + ", settledAt=" + settledAt + "}";
    }
}
