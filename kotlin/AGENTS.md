# AGENTS.md

Instructions for AI agents working on the Kotlin time-deposit kata. Follow these
alongside `README.md`.

## Basic rules

- Never append comments in sources, scripts and automations
- **Never change `TimeDepositCalculator.updateBalance`.** It is correct and running in
  production; preserve its results exactly. The code is the source of truth — where the
  README and the code disagree, the code wins.
- **Exactly two REST endpoints**, no more:
  1. Retrieve all time deposits.
  2. Update all balances (optional date parameter, defaults to today).
  OpenAPI/Swagger docs and any health endpoint do not count toward this limit.
- **Prove results are unchanged:** tests must assert **literal expected values** and must
  never re-implement the calculation in test code.
- Build and test with `mvn test` (run from `kotlin/`).
- Follow Hexagonal Architecture and SOLID. The API contract lives in `openapi/api.yaml`
  (OpenAPI-first; generated interfaces are the source of truth for controllers).
- Record assumptions in `ASSUMPTIONS.md` and AI workflow details in `AI_USAGE.md`
  (see "AI usage tracking" below).
- Commit atomically (one logical change per commit).

## AI usage tracking

- **Log every AI interaction to `AI_USAGE.md`.** Append one entry per request, including
  follow-ups and corrections — this is a full usage history, not a summary.
- Each entry records, in order:
  1. `## <ISO date> <short title>` — the session heading.
  2. `**Prompt:**` — the user's exact request, verbatim.
  3. `**Actions:**` — what the AI did: files changed, commands run, decisions made.
  4. `**Result:**` — the outcome and any open follow-ups.
- Keep entries in chronological order (newest at the bottom).
- Commit `AI_USAGE.md` updates atomically alongside the change they describe.

## TDD / BDD

- **TDD:** red → green → refactor. Write a failing test first, make it pass, then refactor.
- **Testcontainers:** integration tests must run against a real PostgreSQL via
  Testcontainers (extend `src/test/kotlin/org/ikigaidigital/support/AbstractPostgresIntegrationTest.kt`).
- **Cucumber (BDD):** express acceptance criteria as Gherkin `.feature` files
  (Given/When/Then scenarios) with Kotlin step definitions. Every user-facing behaviour —
  retrieve, update, and the interest rules — must have a Cucumber scenario. Scenarios
  document intent; JUnit unit tests cover the implementation details.

## Versioning, releases & commits

- **Conventional Commits** (enforced by githooks):
  - `feat:` — new feature → MINOR bump
  - `fix:` — bug fix → PATCH bump
  - `feat!:` / `fix!:` or a `BREAKING CHANGE:` footer → MAJOR bump
  - `refactor:`, `docs:`, `test:`, `chore:`, `build:`, `ci:` → no version bump
- **SemVer** (`MAJOR.MINOR.PATCH`), kept in `pom.xml` `<version>`.
- **CHANGELOG.md:** keep it up to date (Keep a Changelog style). Every release gets an entry
  with version, date, and grouped Added / Changed / Fixed notes.
- **Githooks** (`.git/hooks/`):
  - `commit-msg` — reject commit messages that are not valid Conventional Commits.
  - `pre-push` — run `mvn test` and fail the push on failure.
