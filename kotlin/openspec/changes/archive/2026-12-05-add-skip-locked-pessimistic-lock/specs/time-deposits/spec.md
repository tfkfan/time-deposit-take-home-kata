# Spec Delta

## ADDED Requirements

### Requirement: Concurrent balance updates lock deposits and skip locked rows
The system SHALL lock each deposit it processes during a balance update using a pessimistic
lock that skips rows already locked by another transaction, so that concurrent update
requests do not block on or double-process the same deposit.

#### Scenario: Update skips deposits locked by another transaction
- **WHEN** a balance update runs while another transaction holds a lock on one or more deposits
- **THEN** the update processes only the deposits it can lock and skips the locked ones
