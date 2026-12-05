# Proposal

## Why

`TimeDepositService.updateBalances` reads every deposit with a plain, non-locking query.
When two `update-balances` requests run concurrently they can read the same rows at the same
time and both process the same deposit, because nothing serializes the claim on a row.
Locking the update path with `SELECT ... FOR UPDATE SKIP LOCKED` lets each request process
only the deposits it can lock, skipping rows another transaction already holds.

## What Changes

- Add a pessimistic, skip-locked read to the update path so concurrent balance updates claim
  disjoint sets of deposits instead of double-processing.
- The retrieve path (`getAll`) keeps the existing non-locking read, so a GET never blocks or
  acquires row locks.
- No change to interest rules, rounding, the exact-date idempotency filter, or the REST
  contract.

## Capabilities

### New Capabilities

<!-- None -->

### Modified Capabilities

- `time-deposits`: gains a requirement that concurrent balance updates lock deposits and skip
  rows already locked by another transaction.

## Impact

- `persistence/repository/TimeDepositPort.kt` — new `findAllOrderedByIdForUpdate()` method.
- `persistence/repository/TimeDepositRepository.kt` — implement it with
  `@Lock(LockModeType.PESSIMISTIC_WRITE)` plus a `skip locked` timeout hint over an
  `ORDER BY id` query.
- `service/TimeDepositService.kt` — `updateBalances` reads via the locking method; `getAll`
  unchanged.
- Tests — a repository integration test proving locked rows are skipped; full regression.
- `ASSUMPTIONS.md` / `AI_USAGE.md` — record the locking decision and the workflow entry.
