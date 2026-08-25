# Live Football World Cup Scoreboard

A lightweight, in-memory Java library that manages live football match scores. Implemented as
a Maven package following a custom Spec-Driven Development (SDD) process for code generation,
testing, and review.

---

## Project Structure

```
com.sportradar.scoreboard
├── ScoreboardService         (public interface — core API contract)
├── InMemoryScoreboard        (default implementation)
├── Match                     (immutable domain entity)
├── MatchEvent                (sealed event hierarchy for the event log)
└── MatchNotFoundException    (unchecked domain exception)
```

---

## Core Operations

| Method | Description |
|---|---|
| `startMatch(homeTeam, awayTeam)` | Registers a new match with an initial score of 0–0 and returns it |
| `updateScore(match, homeScore, awayScore)` | Updates match scores; returns a new immutable `Match` instance |
| `finishMatch(match)` | Removes a match from the scoreboard; both teams become available again |
| `getSummary()` | Returns all in-progress matches sorted by total score descending, then by most recently started first |
| `getMatchEvents(match)` | Returns the full chronological event log for a match (including finished matches) |

---

## Summary Ordering Logic

1. **Total score descending** — `homeScore + awayScore`
2. **Start sequence descending** (tie-breaker) — the most recently started match appears first
   when total scores are equal

This is fully covered by the acceptance test in `ScoreboardAcceptanceTest.java` using the
exact scenario from the SDD.

---

## Additional Feature — Event Log (`getMatchEvents`)

Every state-changing operation appends an immutable `MatchEvent` to an internal append-only log:

- `MatchEvent.MatchStarted` — emitted by `startMatch`
- `MatchEvent.ScoreUpdated` — emitted by `updateScore`
- `MatchEvent.MatchFinished` — emitted by `finishMatch`

Each event carries an `Instant` timestamp. Finished match logs are retained for the lifetime
of the scoreboard instance, enabling audit trails and replay capabilities without altering
core scoreboard behaviour.

---

## Assumptions & Design Reasoning

- **Team names are case-sensitive strings.** `"Mexico"` and `"mexico"` are treated as distinct teams.
- **A team can only participate in one match at a time.** Attempting to start a second match
  while a team is active throws `IllegalStateException`.
- **Scores are absolute, not incremental.** `updateScore` accepts the new absolute score, not a delta.
- **The scoreboard is not persistent.** It is in-memory only and does not survive JVM restarts.
- **`Match` is immutable.** Each `updateScore` call produces a new `Match` record. Callers
  must use the returned reference for subsequent operations.
- **Tie-breaking uses a monotonic `long` counter, not wall-clock time.** This is deterministic
  and collision-free, unlike `Instant`-based approaches.
- **Single-threaded by default.** The implementation is not thread-safe. Callers are
  responsible for external synchronisation if concurrent access is required.

---

## Trade-offs

| Decision | Alternative | Reasoning |
|---|---|---|
| In-memory storage | Database-backed | Keeps the library self-contained and simple for this exercise scope |
| `long startSequence` for tie-breaking | `Instant` timestamp | Deterministic, collision-free, and easy to test |
| Plain `String`/`int` fields | `Team`/`Score` value objects | Avoids over-engineering for a small domain |
| `LinkedHashMap` keyed by team pair | List scan | O(1) lookup for update/finish operations |
| `HashSet` for active teams | Scanning matches map | O(1) team availability check without full iteration |
| Sealed `MatchEvent` interface | Plain class hierarchy | Enables exhaustive pattern matching and guarantees no external subtypes |
| `getMatchEvents` as extra operation | Sorter, query-by-team, pause/resume | Richer in domain logic; enables audit trails and future replay without touching core behaviour |

---

## SDD-Driven Development Process

This project followed a custom **Spec-Driven Development (SDD)** workflow throughout its lifecycle:

1. **Environment preparation** — Maven project scaffolding, JDK configuration, and dependency
   resolution were performed before any implementation.
2. **SDD compliance-first implementation** — all classes and methods were implemented directly
   against the SDD contract, not inferred from ad-hoc requirements.
3. **Test generation from SDD** — unit, acceptance, and edge-case tests were derived from the
   SDD's testing strategy section using the `/sdd-test-generator` workflow.
4. **Automated SDD compliance review** — the `/sdd-reviewer` workflow validated every SDD
   section (data model, API, validation rules, ordering logic, event log, edge cases) against
   the actual codebase before committing.
5. **Javadoc as first-class deliverable** — all public API types and methods are fully
   documented with Javadoc, including `@param`, `@return`, and `@throws` tags aligned with
   SDD specifications.

---

## Building & Testing

Prerequisites: JDK 21+, Maven 3.6+

```bash
mvn clean test
```

**Test summary:**

| Test Class | Tests | Focus |
|---|---|---|
| `InMemoryScoreboardTest` | 28 | Unit tests for all 4 core operations |
| `MatchEventsTest` | 9 | Event log behaviour |
| `MatchTest` | 6 | `Match` record immutability and `totalScore` |
| `ScoreboardAcceptanceTest` | 1 | Full SDD example scenario |
| **Total** | **44** | **0 failures** |

---

## Requirements

- Java 21
- JUnit Jupiter 5.11.4 (test scope)
- Maven 3.6+
