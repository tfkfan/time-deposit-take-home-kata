INSERT INTO time_deposits (id, plan_type, opened_date, last_interest_applied_date, balance) VALUES
    (1, 'basic', '2024-01-01', NULL, 1234567.00),
    (2, 'student', '2024-01-01', NULL, 50000.00),
    (3, 'premium', '2024-01-01', NULL, 250000.00),
    (4, 'gold', '2024-01-01', NULL, 100000.00);

INSERT INTO withdrawals (id, time_deposit_id, amount, date) VALUES
    (1, 2, 250.00, '2024-06-30'),
    (2, 2, 500.00, '2024-08-15');
