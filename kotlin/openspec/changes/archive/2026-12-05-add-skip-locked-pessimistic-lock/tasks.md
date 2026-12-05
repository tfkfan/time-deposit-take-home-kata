# Tasks

## 1. Red: failing skip-locked repository test

- [x] 1.1 Add a `TimeDepositRepositoryTest` case that opens a second `DataSource` connection, holds a `SELECT ... FOR UPDATE` lock on deposit id 1, calls the not-yet-existing `findAllOrderedByIdForUpdate()`, and asserts the result excludes id 1 but includes ids 2, 3, 4; verify `mvn -q -Dmaven.repo.local=.m2repo -Dgitbuildhook.gitconfig.skip=true -Dtest=TimeDepositRepositoryTest test` fails to compile (red).

## 2. Implement the locking read

- [x] 2.1 Add `findAllOrderedByIdForUpdate(): List<TimeDepositEntity>` to `TimeDepositPort`; verify the project compiles with `mvn -q -Dmaven.repo.local=.m2repo -Dgitbuildhook.gitconfig.skip=true test-compile`.
- [x] 2.2 Implement it in `TimeDepositRepository` with `@Lock(LockModeType.PESSIMISTIC_WRITE)` plus `@QueryHints(QueryHint(name = AvailableSettings.JAKARTA_LOCK_TIMEOUT, value = "-2"))` over `@Query("SELECT t FROM TimeDepositEntity t ORDER BY t.id ASC")`, keeping `findAllByOrderByIdAsc()` non-locking; verify the skip-locked test from 1.1 passes (green).
- [x] 2.3 Change `TimeDepositService.updateBalances` to read via `findAllOrderedByIdForUpdate()` (leave `getAll()` on `findAllOrderedById()`); verify `mvn -q -Dmaven.repo.local=.m2repo -Dgitbuildhook.gitconfig.skip=true -Dtest=TimeDepositServiceTest,TimeDepositRepositoryTest test` passes.

## 3. Regression and docs

- [x] 3.1 Run `mvn clean test` with `TESTCONTAINERS_RYUK_DISABLED=true` and the `.m2repo`/`gitbuildhook` flags and verify the full suite passes with unchanged literal legacy values; also run `mvn -q -Pcucumber test` and verify the scenarios pass.
- [x] 3.2 Update `ASSUMPTIONS.md` (update path uses a pessimistic skip-locked read; retrieve path stays non-locking) and append the `AI_USAGE.md` entry for this change; verify both files reflect the decision.

## Workflow follow-up

- Sync the `time-deposits` delta spec to the main specs before archiving.
- Archive the change after the project's review requirements are satisfied.
