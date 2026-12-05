# AI_USAGE.md

AI prompts and usage history for the Kotlin time-deposit kata.

## 2026-12-05 Add AI usage-tracking rule

**Prompt:** add rule to save all the ai prompts/usage history to AI_USAGE.md

**Actions:** Added a new "AI usage tracking" section to `AGENTS.md` (and updated the
existing "Basic rules" bullet to point to it). The rule requires logging every AI
interaction — prompt verbatim, actions, and result — to `AI_USAGE.md` in chronological
order.

**Result:** Rule added. `AI_USAGE.md` now records this first entry.

## 2026-12-05 Fix JGit shutdown-hook NoClassDefFoundError

**Prompt:** fix Exception in thread "Thread-2" java.lang.NoClassDefFoundError: org/eclipse/jgit/internal/JGitText
	at org.eclipse.jgit.internal.util.ShutdownHook.cleanup(ShutdownHook.java:85)
	at java.base/java.lang.Thread.run(Thread.java:1575)
Caused by: java.lang.ClassNotFoundException: org.eclipse.jgit.internal.JGitText

**Actions:** Reproduced the error by running the `maven-semantic-gitlog` `changelog`
goal directly (`mvn -o team.yi.maven.plugin:maven-semantic-gitlog:0.22.27:changelog -Dmaven.repo.local=.m2repo`).
Traced the cause: `maven-semantic-gitlog:0.22.27` → `team.yi.tools:semantic-gitlog:0.8.20` →
`org.eclipse.jgit:6.8.0.202311291450-r`. JGit 6.8.0 registers a JVM shutdown hook
(`ShutdownHook`) that references `JGitText` lazily; when Maven disposes the plugin
classloader realm at build end, the hook throws `NoClassDefFoundError` at JVM exit.
The fix landed in JGit 6.10.0 (pre-loads `JGitText` in `CleanupService`). Added a
`<jgit.version>6.10.0.202406032230-r</jgit.version>` property and a plugin-level
`<dependencies>` override pinning JGit for `maven-semantic-gitlog` in `pom.xml`.
Verified the plugin now resolves JGit 6.10.0 and the changelog goal exits cleanly.

**Result:** Error eliminated (build now ends with `BUILD SUCCESS` and no shutdown-hook
exception). Not committed: the `.git` directory is on a read-only filesystem in this
environment, so no commit was possible.

## 2026-12-05 Propose time-deposit microservice change (OpenSpec)

**Prompt:** /openspec-propose Explore README.md file and implement the microservice
described. Keep .md files updated according to requirements

**Actions:** Ran the `openspec-propose` workflow (planning only, no implementation).
Explored `README.md`, `AGENTS.md`, `ASSUMPTIONS.md`, `pom.xml`, `openapi/api.yaml`, the
existing source tree, migrations, tests, and the Cucumber feature. Created the OpenSpec
change `implement-time-deposit-microservice` with all four spec-driven artifacts:
`proposal.md`, `specs/time-deposits/spec.md`, `design.md`, and `tasks.md`. The proposal
introduces one new capability (`time-deposits`); the spec captures the two endpoints, the
plan interest rules (with literal expected values), rounding, `lastInterestAppliedDate`,
and persistence; the design records the endpoint paths, Hexagonal package layout, money
handling, Flyway schema/seed, and the testing strategy; the tasks break the work into
six dependency-ordered groups. Validated the change with `openspec validate` (normal and
strict).

**Result:** All planning artifacts complete and valid. No implementation performed —
awaiting the apply workflow. Open follow-up: implement the change via
`/openspec-apply-change`.
