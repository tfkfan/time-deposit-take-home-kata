# Spec Delta

## MODIFIED Requirements

### Requirement: Update balances for an optional as-of date
The system SHALL expose an endpoint that updates the balance of every time deposit for a
given as-of date and persists the results. A deposit whose `lastInterestAppliedDate` already
equals the as-of date SHALL be left unchanged and SHALL NOT be passed to persistence for
saving. The as-of date is optional and SHALL default to today when omitted.

#### Scenario: Update with an explicit date
- **WHEN** a client updates balances with an as-of date
- **THEN** every deposit whose last interest applied date differs from that date is recalculated for that date and persisted

#### Scenario: Update defaults to today
- **WHEN** a client updates balances without a date
- **THEN** the update uses today's date

#### Scenario: Updated balances are persisted
- **WHEN** balances are updated and then all time deposits are retrieved
- **THEN** the retrieved balances reflect the update

#### Scenario: Repeat update for the same date is idempotent
- **WHEN** a deposit has already had interest applied as of a date and a client updates balances with that same date
- **THEN** the deposit's balance and last interest applied date are unchanged and it is not re-persisted
