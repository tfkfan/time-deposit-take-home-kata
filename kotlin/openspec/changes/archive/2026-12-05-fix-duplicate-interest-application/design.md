# Design

## Context

`TimeDepositService.updateBalances(asOfDate)` currently loads every entity, maps them to
domain objects, partitions by plan type/age, runs the legacy and Drools engines over the two
partitions, copies each domain back onto its entity, and saves the entire list. Neither engine
reads `lastInterestAppliedDate`, so a repeat call for the same date re-applies one more month of
interest. See proposal.md for motivation.

`TimeDepositCalculator.updateBalance` is the production source of truth and must not be edited;
the fix must live outside it. The repository port (`TimeDepositPort`) exposes only
`findAllOrderedById()` and `saveAllDeposits(entities)`.

## Goals / Non-Goals

**Goals:**

- Make `update-balances` idempotent for a repeated as-of date: a deposit already updated as of
  that date is left byte-for-byte unchanged and is not passed to `saveAllDeposits`.
- Preserve the existing routing/rounding results exactly for deposits that are not skipped.

**Non-Goals:**

- No change to the calculators, the REST contract, the domain model, the schema, or the
  repository/port interface.
- No change to how a *different* as-of date is handled (earlier or later dates still recalculate).

## Decisions

### 1. Filter in the service, before calculation and before saving

In `updateBalances`, partition the mapped domain objects into `alreadyUpdated`
(`lastInterestAppliedDate == asOfDate`) and `pending` (everything else). Only `pending` is routed
to the engines and only `pending`'s entities are handed to `saveAllDeposits`.

- Rationale: the orchestration layer is the single place both engines and the persistence call
  meet, so the guard is applied exactly once.
- Alternative rejected — guarding inside each calculator: duplicates the rule across two engines
  and would still require touching `LegacyInterestCalculator`'s delegation target.
- Alternative rejected — filtering in `saveAllDeposits`: by then the balance has already been
  mutated (interest double-applied), so it is too late.

### 2. Exact-equality idempotency boundary (`lastInterestAppliedDate == asOfDate`)

A deposit is skipped only when its stored `lastInterestAppliedDate` equals the requested date.
`null`, earlier, and later dates all fall into `pending` and are recalculated.

- Rationale: confirmed with the requester and matches the observed bug (the second
  `2024-02-15` post compounds; a different date does not).
- LocalDate equality is used; `null == date` is false, so never-updated deposits are always
  recalculated.

### 3. Repository/port contract unchanged; skip by omission

`TimeDepositPort` gains no new methods. "Not received at repository level" is satisfied by simply
not including already-updated entities in the `saveAllDeposits` argument list.

- Alternative rejected — a `findAllUpdatedAsOf(asOfDate)` query to skip at the source: adds a
  query and index surface for a data set that is already fully loaded in memory; the in-memory
  filter is simpler and keeps the port minimal.

### 4. Response still returns the full deposit list in id order

`applyDomain` mutates the already-loaded entities in place, so after saving only `pending`, map
the original `entities` list (still id-ordered) to responses. Already-updated deposits are
untouched, pending deposits carry their new values. This preserves the "returns all deposits,
ordered by id" behavior the endpoint and its tests rely on.

## Risks / Trade-offs

- [Filter placed in the wrong spot would still double-apply] → unit test asserts a repeated-date
  call leaves `FakePort.saved` containing only the pending entities with literal unchanged
  balances for skipped ones.
- [In-place mutation makes ordering fragile if entities are re-sorted later] → the response is
  built from the single `entities` list captured up front; no re-query.
- [JPA dirty checking still flushes the whole managed list on commit] → skipped entities are
  unmodified, so nothing changes for them; the requirement targets the explicit repository call,
  which is satisfied.

## Migration Plan

- Normal build and deploy: `mvn test`, then the existing run scripts. No database or schema
  migration. Rollback is a plain revert; no data format changes.
