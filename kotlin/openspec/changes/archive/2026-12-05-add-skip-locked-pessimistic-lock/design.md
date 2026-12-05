# Design

## Context

Spring Boot / Kotlin Hexagonal project. `TimeDepositPort.findAllOrderedById()` is implemented
by `TimeDepositRepository.findAllByOrderByIdAsc()` (a plain `ORDER BY id` derived query) and is
called from two places in `TimeDepositService`: `getAll()` (`@Transactional(readOnly = true)`)
and `updateBalances()` (`@Transactional`). A `FOR UPDATE`/`FOR NO KEY UPDATE` lock is rejected
inside a read-only transaction on PostgreSQL, so the lock cannot be applied to the shared
`findAllOrderedById()` without breaking `getAll()`. The user chose to lock only the update path.

## Goals / Non-Goals

**Goals:**

- Lock the deposits read by `updateBalances` with `SELECT ... FOR NO KEY UPDATE SKIP LOCKED`.
- Keep `getAll()` non-locking and read-only.

**Non-Goals:**

- No change to interest rules, rounding, the exact-date idempotency filter, the REST contract,
  or the schema.

## Decisions

### 1. Add a dedicated locking read on the port

Add `findAllOrderedByIdForUpdate(): List<TimeDepositEntity>` to `TimeDepositPort`. `updateBalances`
uses it; `getAll()` keeps using `findAllOrderedById()`.

- Rationale: isolates the lock to the write path without touching the read path's transaction
  semantics.
- Alternative rejected — locking the shared `findAllOrderedById()`: breaks `getAll()`'s
  read-only transaction on PostgreSQL.

### 2. Pessimistic write lock with `SKIP LOCKED` via Spring Data annotations

Implement the port method in `TimeDepositRepository` as:

```kotlin
@Lock(LockModeType.PESSIMISTIC_WRITE)
@QueryHints(QueryHint(name = AvailableSettings.JAKARTA_LOCK_TIMEOUT, value = "-2"))
@Query("SELECT t FROM TimeDepositEntity t ORDER BY t.id ASC")
fun findAllWithLockSkipLocked(): List<TimeDepositEntity>
```

- `LockModeType.PESSIMISTIC_WRITE` renders `FOR NO KEY UPDATE` on PostgreSQL; the
  `jakarta.persistence.lock.timeout = -2` hint renders `SKIP LOCKED` (Hibernate maps `-2` to
  `LockOptions.SKIP_LOCKED`).
- Rationale: the standard Spring Data JPA / Hibernate way to express `FOR UPDATE SKIP LOCKED`
  without writing native SQL; keeps result ordering by id.
- Alternative rejected — native `@Query(..., nativeQuery = true)` with literal `FOR UPDATE SKIP
  LOCKED`: works but leaks Postgres-specific SQL and bypasses Hibernate's lock plumbing.

### 3. Keep `findAllByOrderByIdAsc()` unchanged for reads

`findAllOrderedById()` continues to delegate to the plain derived query, so `getAll()` stays
read-only and non-locking.

## Risks / Trade-offs

- [Lock query in a read-only transaction would fail] → the new method is only called from the
  read-write `updateBalances`; `getAll()` is untouched.
- [`SKIP LOCKED` requires an active transaction] → `updateBalances` is `@Transactional`; the
  repository test wraps the call in a transaction and holds the competing lock on a separate
  connection.
- [Skipping locked rows silently drops work] → accepted by design: a skipped row is being
  processed by another in-flight update for the same as-of date, and the exact-date idempotency
  filter covers the commit-order case.

## Migration Plan

- Normal build + restart (`mvn test`, then the existing run scripts). No schema or data
  migration. Rollback is a plain revert; the read path never changes.
