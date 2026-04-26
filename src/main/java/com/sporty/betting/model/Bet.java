package com.sporty.betting.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "bets")
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String betId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String eventId;

    @Column(nullable = false)
    private String eventMarketId;

    @Column(nullable = false)
    private String selectedWinnerId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal betAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BetStatus status = BetStatus.PENDING;

    @Column(nullable = false)
    private Instant placedAt = Instant.now();

    public enum BetStatus {
        PENDING, SETTLED
    }

    public Bet() {}

    public Bet(String userId, String eventId, String eventMarketId, String selectedWinnerId, BigDecimal betAmount) {
        this.userId = userId;
        this.eventId = eventId;
        this.eventMarketId = eventMarketId;
        this.selectedWinnerId = selectedWinnerId;
        this.betAmount = betAmount;
    }

    public String getBetId() { return betId; }
    public void setBetId(String betId) { this.betId = betId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getEventMarketId() { return eventMarketId; }
    public void setEventMarketId(String eventMarketId) { this.eventMarketId = eventMarketId; }

    public String getSelectedWinnerId() { return selectedWinnerId; }
    public void setSelectedWinnerId(String selectedWinnerId) { this.selectedWinnerId = selectedWinnerId; }

    public BigDecimal getBetAmount() { return betAmount; }
    public void setBetAmount(BigDecimal betAmount) { this.betAmount = betAmount; }

    public BetStatus getStatus() { return status; }
    public void setStatus(BetStatus status) { this.status = status; }

    public Instant getPlacedAt() { return placedAt; }
    public void setPlacedAt(Instant placedAt) { this.placedAt = placedAt; }
}
