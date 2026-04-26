# Sports Betting Settlement Trigger Service

A Spring Boot application that simulates sports betting event outcome handling and bet settlement via **Kafka** and **RocketMQ** (mocked).

---

## Architecture

```
┌───────────────┐   POST /api/v1/event-outcomes    ┌──────────────────────┐
│  REST Client  │ ──────────────────────────────►  │  EventOutcomeController│
└───────────────┘                                   └──────────┬───────────┘
                                                               │ publish
                                                               ▼
                                                   ┌──────────────────────┐
                                                   │  EventOutcomeProducer│
                                                   │  (Kafka Producer)    │
                                                   └──────────┬───────────┘
                                                              │ topic: event-outcomes
                                                              ▼
                                                   ┌──────────────────────┐
                                                   │  EventOutcomeConsumer│
                                                   │  (Kafka Consumer)    │
                                                   └──────────┬───────────┘
                                                              │
                                                              ▼
                                                   ┌──────────────────────┐
                                                   │  BetSettlementService│
                                                   │  - query H2 DB       │
                                                   │  - mark bets SETTLED │
                                                   └──────────┬───────────┘
                                                              │ send
                                                              ▼
                                                   ┌──────────────────────┐
                                                   │MockBetSettlementProd.│
                                                   │  (RocketMQ Mock)     │
                                                   │  logs payload to     │
                                                   │  topic: bet-settlements│
                                                   └──────────────────────┘
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+     |
| Maven | 3.8+   |
| Docker & Docker Compose | any recent version |

---

## Quick Start

### 1. Start Kafka with Docker Compose

```bash
docker-compose up -d
```

This starts:
- **Zookeeper** on port `2181`
- **Kafka broker** on port `9092`
- **Kafka UI** on [http://localhost:8090](http://localhost:8090) (browse topics)

Wait ~10 seconds for Kafka to be ready.

### 2. Build the application

```bash
mvn clean package -DskipTests
```

### 3. Run the application

```bash
java -jar target/betting-settlement-service-1.0.0.jar
```

Or directly with Maven:

```bash
mvn spring-boot:run
```

The application starts on **http://localhost:8080**.

---

## API Reference

### POST `/api/v1/event-outcomes` — Publish an event outcome

Publishes the result of a sports event to the Kafka `event-outcomes` topic.  
The Kafka consumer picks it up asynchronously and settles all matching pending bets.

**Request body:**
```json
{
  "eventId":       "event-001",
  "eventName":     "UEFA Champions League Final",
  "eventWinnerId": "team-A"
}
```

**Response `202 Accepted`:**
```json
{
  "status":  "accepted",
  "message": "Event outcome for eventId='event-001' published to Kafka.",
  "eventId": "event-001"
}
```

**cURL example:**
```bash
curl -X POST http://localhost:8080/api/v1/event-outcomes \
  -H "Content-Type: application/json" \
  -d '{
    "eventId":       "event-001",
    "eventName":     "UEFA Champions League Final",
    "eventWinnerId": "team-A"
  }'
```

---

### GET `/api/v1/bets` — List all bets

Returns all bets in the in-memory database. Use this to inspect seed data and verify settlement status changes.

```bash
curl http://localhost:8080/api/v1/bets
```

---

### GET `/api/v1/health` — Health check

```bash
curl http://localhost:8080/api/v1/health
# {"status":"UP"}
```

---

## Seed Data

The application auto-loads sample bets on startup (`src/main/resources/data.sql`):

| Bet ID  | User    | Event     | Market    | Selected Winner | Amount  |
|---------|---------|-----------|-----------|-----------------|---------|
| bet-001 | user-001 | event-001 | market-001 | team-A         | $50.00  |
| bet-002 | user-002 | event-001 | market-001 | team-A         | $100.00 |
| bet-003 | user-003 | event-001 | market-001 | team-B         | $75.00  |
| bet-004 | user-004 | event-001 | market-001 | team-B         | $200.00 |
| bet-005 | user-001 | event-002 | market-002 | team-C         | $30.00  |
| bet-006 | user-005 | event-002 | market-002 | team-D         | $120.00 |
| bet-007 | user-006 | event-002 | market-002 | team-C         | $60.00  |
| bet-008 | user-007 | event-003 | market-003 | player-X       | $80.00  |
| bet-009 | user-008 | event-003 | market-003 | player-Y       | $45.00  |

**Test scenario:** POST `event-001` with `eventWinnerId: "team-A"` → bets 001 & 002 win, bets 003 & 004 lose. All four are marked `SETTLED`.

---

## How the Settlement Works

1. **API** receives `POST /api/v1/event-outcomes` with the event result.
2. **Kafka Producer** (`EventOutcomeProducer`) serialises the payload as JSON and sends it to the `event-outcomes` topic (keyed by `eventId`).
3. **Kafka Consumer** (`EventOutcomeConsumer`) listens to `event-outcomes`, deserialises the message, and calls `BetSettlementService`.
4. **BetSettlementService** queries the H2 database for all `PENDING` bets with the matching `eventId`, marks each one `SETTLED`, and calls the settlement producer.
5. **MockBetSettlementProducer** (RocketMQ mock) serialises each `BetSettlement` to JSON and logs it, simulating a send to the `bet-settlements` RocketMQ topic.

---

## H2 Console

Browse the live in-memory database at [http://localhost:8080/h2-console](http://localhost:8080/h2-console).

| Field | Value |
|-------|-------|
| JDBC URL | `jdbc:h2:mem:bettingdb` |
| Username | `sa` |
| Password | _(empty)_ |

---

## RocketMQ Note

As permitted by the exercise conditions, RocketMQ is **mocked** — no external broker is needed.  
`MockBetSettlementProducer` implements the `BetSettlementProducer` interface and logs the full JSON payload.  
To swap in a real RocketMQ implementation, create a new `@Component` that implements `BetSettlementProducer` using `RocketMQTemplate` and remove (or qualify) the mock bean.

---

## Project Structure

```
src/main/java/com/sporty/betting/
├── SportsBettingApplication.java          # Entry point
├── config/
│   └── KafkaConfig.java                   # Kafka producer/consumer/topic config
├── controller/
│   └── EventOutcomeController.java        # REST endpoints
├── kafka/
│   ├── EventOutcomeProducer.java          # Kafka producer
│   └── EventOutcomeConsumer.java          # Kafka listener
├── messaging/
│   ├── BetSettlementProducer.java         # Interface (RocketMQ contract)
│   └── MockBetSettlementProducer.java     # Mock implementation
├── model/
│   ├── Bet.java                           # JPA entity
│   ├── EventOutcome.java                  # Kafka message / API request model
│   └── BetSettlement.java                 # RocketMQ message payload
├── repository/
│   └── BetRepository.java                 # Spring Data JPA repository
└── service/
    └── BetSettlementService.java          # Core settlement logic
```
