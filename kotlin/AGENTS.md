# AGENTS.md

Instructions for AI agents working on the Kotlin time-deposit kata. Follow these
alongside `README.md`.

## Basic rules

- Never append comments in sources, scripts and automations
- **Never change `TimeDepositCalculator.updateBalance`.** It is correct and running in
  production; preserve its results exactly. The code is the source of truth — where the
  README and the code disagree, the code wins.
- **Never change `README.md`.**
- **Ignore`FEEDBACK.md`.**
- **Do not read README.md applying openspec features - you got specs and it should be enough.**
- **Exactly two REST endpoints**, no more:
  1. Retrieve all time deposits.
  2. Update all balances (optional date parameter, defaults to today).
  OpenAPI/Swagger docs and any health endpoint do not count toward this limit.
- **Prove results are unchanged:** tests must assert **literal expected values** and must
  never re-implement the calculation in test code.
- Keep errors contract as core exception management engine and extend it for the new error types. No Exception, RuntimeException throw is allowed, use BusinessException everywhere.
- Build and test with `mvn test` (run from `kotlin/`).
- Follow Hexagonal Architecture and SOLID. The API contract lives in `openapi/api.yaml`
  (OpenAPI-first; generated interfaces are the source of truth for controllers).
- Record assumptions in `ASSUMPTIONS.md` and AI workflow details in `AI_USAGE.md`
  (see "AI usage tracking" below). Remove an already existing assumptions if it has been solved.

## Package structure

Follow Hexagonal Architecture and keep this package layout. New code goes in its
appropriate package — never add a layer or package outside this structure:

```
src/main/kotlin/org/ikigaidigital/
├── api/                      # inbound adapter — REST controllers
├── errors/                   # errors contract, types and handlers
├── configuration/            # Spring & infrastructure configuration
├── persistence/              # outbound adapter — PostgreSQL
│   ├── entity/               # JPA entities
│   ├── mapper/               # entity ↔ domain mappers
│   └── repository/           # Spring Data repositories
├── service/                  # application services + ports (the hexagon)
├── shared/                   # code shared across layers
├── Application.kt            # Spring Boot entrypoint
├── TimeDeposit.kt            # domain model
└── TimeDepositCalculator.kt  # domain calculation (see "Basic rules")
```

Tests mirror the main package layout under `src/test/kotlin/org/ikigaidigital/`
(`api`, `bdd`, `persistence`, `service`, `support`).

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
