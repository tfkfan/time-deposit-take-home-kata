# Proposal

## Why

`update-balances` recalculates and re-persists every deposit on every call, ignoring each
deposit's `lastInterestAppliedDate`. Posting the endpoint twice with the same `date` therefore
compounds interest a second time (e.g. `100166.73` → `100250.20` instead of staying at
`100166.73`), so the update is not idempotent.

## What Changes

- `update-balances` SHALL skip any deposit whose `lastInterestAppliedDate` equals the requested
  as-of date: its balance and date are left unchanged, and it is not re-calculated.
- A deposit skipped for that reason SHALL NOT be passed to the repository for saving.
- A deposit whose `lastInterestAppliedDate` differs from the as-of date (including a null or an
  earlier/later date) is still recalculated as before.

## Capabilities

### New Capabilities

<!-- None -->

### Modified Capabilities

- `time-deposits`: the "Update balances" requirement gains idempotency — a repeat update for the
  same as-of date leaves already-updated deposits untouched.

## Impact

- `service/TimeDepositService.kt` — filter out deposits already updated as of the requested date
  before calculating and before saving; return the full deposit list (unchanged entries included)
  in the response.
- `persistence/` — no change; the port/repository contract is unchanged, only the set of entities
  passed to `saveAllDeposits` shrinks.
- Tests — `TimeDepositServiceTest` and `TimeDepositsApiIntegrationTest` gain an idempotency case
  asserting literal unchanged balances for a repeated date; a Cucumber scenario documents the
  behavior.
- `ASSUMPTIONS.md` / `AI_USAGE.md` — record the idempotency decision and the workflow entry.
