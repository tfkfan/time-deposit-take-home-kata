# time-deposits Specification

## Purpose

Defines the externally observable behavior of the time-deposit product: retrieving every
time deposit with its withdrawals, and updating each deposit's balance by applying the
interest rules for an optional as-of date.

## Requirements

### Requirement: Retrieve all time deposits
The system SHALL expose an endpoint that returns every persisted time deposit, each
including its id, plan type, balance, opened date, last interest applied date, and list
of withdrawals.

#### Scenario: Response includes all deposit fields
- **WHEN** a client retrieves all time deposits
- **THEN** each deposit is returned with `id`, `planType`, `balance`, `openedDate`, `lastInterestAppliedDate`, and `withdrawals`

#### Scenario: Withdrawals are attached to their deposit
- **WHEN** a deposit has one or more withdrawals
- **THEN** each withdrawal is returned with its `amount` and `date` under that deposit

#### Scenario: Deterministic ordering
- **WHEN** a client retrieves all time deposits
- **THEN** deposits are ordered by `id` and each deposit's withdrawals are ordered by `id`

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

### Requirement: Concurrent balance updates lock deposits and skip locked rows
The system SHALL lock each deposit it processes during a balance update using a pessimistic
lock that skips rows already locked by another transaction, so that concurrent update
requests do not block on or double-process the same deposit.

#### Scenario: Update skips deposits locked by another transaction
- **WHEN** a balance update runs while another transaction holds a lock on one or more deposits
- **THEN** the update processes only the deposits it can lock and skips the locked ones

### Requirement: Plan interest rules
The system SHALL apply one month of the plan's annual interest rate to a deposit only
when the deposit's age satisfies the plan's threshold. Age is the number of whole days
between the opened date and the as-of date.

#### Scenario: basic plan earns interest once older than 30 days
- **WHEN** a `basic` deposit of 1234567.00 opened on 2024-01-01 is updated as of 2024-02-15
- **THEN** its balance becomes 1235595.81

#### Scenario: student plan earns interest between 31 and 365 days
- **WHEN** a `student` deposit of 50000.00 opened on 2024-01-01 is updated as of 2024-02-15
- **THEN** its balance becomes 50125.00

#### Scenario: no plan earns interest within the first 30 days
- **WHEN** a `basic` deposit of 1000.00 opened on 2024-01-15 is updated as of 2024-02-14
- **THEN** its balance remains 1000.00

#### Scenario: premium plan earns nothing until older than 45 days
- **WHEN** a `premium` deposit of 250000.00 opened on 2024-01-01 is updated as of 2024-02-15
- **THEN** its balance remains 250000.00

#### Scenario: premium plan earns interest once older than 45 days
- **WHEN** a `premium` deposit of 250000.00 opened on 2024-01-01 is updated as of 2024-02-16
- **THEN** its balance becomes 251041.67

#### Scenario: unknown plan type earns nothing
- **WHEN** a deposit with an unknown plan type is updated
- **THEN** its balance remains unchanged

### Requirement: Interest rounding
The system SHALL round the monthly interest to two decimal places using half-up rounding
before adding it to the balance.

#### Scenario: Half-up rounding to two decimal places
- **WHEN** a `premium` deposit of 250000.00 opened on 2024-01-01 is updated as of 2024-02-16
- **THEN** the interest 1041.666... is rounded half-up to 1041.67, yielding a balance of 251041.67

### Requirement: Record when interest was last applied
The system SHALL set a deposit's `lastInterestAppliedDate` to the as-of date when an
update applies interest greater than zero, and SHALL leave it empty otherwise.

#### Scenario: Interest applied records the date
- **WHEN** a deposit earns interest during an update
- **THEN** its `lastInterestAppliedDate` equals the as-of date

#### Scenario: No interest leaves the date empty
- **WHEN** a deposit earns no interest during an update
- **THEN** its `lastInterestAppliedDate` is empty

### Requirement: Deposits and withdrawals are persisted
The system SHALL store deposits and their withdrawals in a database and SHALL seed the
database with demo data; seeding is not an endpoint.

#### Scenario: Seed data is retrievable
- **WHEN** the service starts with its seed data applied
- **THEN** retrieving all time deposits returns the seeded deposits and their withdrawals
