INSERT INTO bets (bet_id, user_id, event_id, event_market_id, selected_winner_id, bet_amount, status, placed_at)
VALUES
    ('bet-001', 'user-001', 'event-001', 'market-001', 'team-A', 50.00,  'PENDING', CURRENT_TIMESTAMP),
    ('bet-002', 'user-002', 'event-001', 'market-001', 'team-A', 100.00, 'PENDING', CURRENT_TIMESTAMP),
    ('bet-003', 'user-003', 'event-001', 'market-001', 'team-B', 75.00,  'PENDING', CURRENT_TIMESTAMP),
    ('bet-004', 'user-004', 'event-001', 'market-001', 'team-B', 200.00, 'PENDING', CURRENT_TIMESTAMP),
    ('bet-005', 'user-001', 'event-002', 'market-002', 'team-C', 30.00,  'PENDING', CURRENT_TIMESTAMP),
    ('bet-006', 'user-005', 'event-002', 'market-002', 'team-D', 120.00, 'PENDING', CURRENT_TIMESTAMP),
    ('bet-007', 'user-006', 'event-002', 'market-002', 'team-C', 60.00,  'PENDING', CURRENT_TIMESTAMP),
    ('bet-008', 'user-007', 'event-003', 'market-003', 'player-X', 80.00, 'PENDING', CURRENT_TIMESTAMP),
    ('bet-009', 'user-008', 'event-003', 'market-003', 'player-Y', 45.00, 'PENDING', CURRENT_TIMESTAMP);
