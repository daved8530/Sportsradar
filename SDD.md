# Solution Design Document (SDD)

## Live Football World Cup Scoreboard

### 1. Problem Statement

Implement a simple Java library in a Maven project that manages a Live Football World Cup Scoreboard supporting multiple simultaneous matches. The library must provide operations to start, update, finish, and list matches in progress with a specific ordering.

### 2. Requirements Summary

#### 2.1 Core Operations (Required)

1. **Start a new match** — add a new in-progress match between two teams with an initial score of 0-0.
2. **Update the score** — update the score of an existing in-progress match.
3. **Finish a match** — remove a match from the scoreboard.
4. **Get a summary of matches in progress** — return matches ordered by:
   - Total score (descending)
   - If total score is tied — the most recently started match first
5. **Add exactly one additional operation of your choice** — a feature selected by the implementer, with distinct git commit and README documentation.

#### 2.2 Deliverables

- Maven-based Java package implementation
- `README.md` documenting assumptions, reasoning, and trade-offs
- `AI.md` documenting AI usage, prompts, and implementation artifacts
- High-quality, review-ready git repository

### 3. Design Overview

The scoreboard is implemented as an in-memory service. It exposes a clear public API while keeping the `Match` domain entity encapsulated.

```
com.sportradar.scoreboard
├── ScoreboardService      (public interface)
├── InMemoryScoreboard     (default implementation)
├── Match                  (immutable domain entity)
└── MatchNotFoundException (domain exception)
```

### 4. Data Model

#### 4.1 `Match`

- `homeTeam`: `String` identifier/name of the home team
- `awayTeam`: `String` identifier/name of the away team
- `homeScore`: non-negative `int`
- `awayScore`: non-negative `int`
- `startSequence`: `long` monotonic counter assigned when the match starts; used for tie-breaking
- `isInProgress` is not stored because only active matches are kept in the scoreboard

#### 4.2 `Scoreboard`

- Holds the collection of in-progress `Match` instances.
- Provides the operations described in the requirements.

### 5. Core Operations

#### 5.1 `startMatch(homeTeam, awayTeam)`

- Validates that neither team is already involved in another in-progress match and that the pair is not already active.
- Creates a `Match` with `homeScore = 0`, `awayScore = 0`, and the next `startSequence`.
- Stores the match and returns a reference to it.

#### 5.2 `updateScore(match, homeScore, awayScore)`

- Validates that the match exists and is in progress.
- Validates that both scores are non-negative.
- Replaces the stored `Match` with a new instance reflecting the new scores (immutability).

#### 5.3 `finishMatch(match)`

- Validates that the match exists.
- Removes the match from the active collection.

#### 5.4 `getSummary()`

- Returns a list of all in-progress matches.
- Sorting:
  1. Compute `totalScore = homeScore + awayScore` for each match.
  2. Sort by `totalScore` descending.
  3. If total scores are equal, sort by `startSequence` descending (most recent first).

### 6. Proposed Additional Operation: `getMatchEvents(match)`

**Feature**: Retrieve the chronological domain event log for a match.

**Rationale**: An append-only event log is a more advanced feature that strengthens the domain model. Each state change (match started, score updated, match finished) is captured as an immutable `MatchEvent`, enabling audit trails, downstream integrations (e.g., notifications, analytics), and future replay capabilities without altering the core scoreboard behavior.

**Implementation**:
- Maintain an internal, append-only `List<MatchEvent>` per active `Match`.
- On each successful `startMatch`, `updateScore`, or `finishMatch`, append the corresponding `MatchEvent` (`MatchStarted`, `ScoreUpdated`, or `MatchFinished`) with an `Instant` timestamp and the relevant payload.
- Expose `getMatchEvents(match)` to return an unmodifiable, chronologically ordered list of events for the supplied match.
- Finished matches retain their event log for a configurable or fixed retention period.

### 7. Ordering Logic

For the example scenario:

| Match | Home | Away | Total | Start Sequence |
|---|---|---|---|---|
| Mexico 0 – Canada 5 | 0 | 5 | 5 | 1 |
| Spain 10 – Brazil 2 | 10 | 2 | 12 | 2 |
| Germany 2 – France 2 | 2 | 2 | 4 | 3 |
| Uruguay 6 – Italy 6 | 6 | 6 | 12 | 4 |
| Argentina 3 – Australia 1 | 3 | 1 | 4 | 5 |

Ordering by total score descending, then start sequence descending (most recent first):

1. Uruguay 6 – Italy 6 (total 12, started 4th)
2. Spain 10 – Brazil 2 (total 12, started 2nd)
3. Mexico 0 – Canada 5 (total 5)
4. Argentina 3 – Australia 1 (total 4, started 5th)
5. Germany 2 – France 2 (total 4, started 3rd)

### 8. Edge Cases & Assumptions

- A team can only play one match at a time; starting a second match with a team already active throws an exception.
- Team names are case-sensitive strings.
- Scores are non-negative integers only.
- Updating or finishing a non-existent match throws `MatchNotFoundException`.
- The scoreboard is not persistent across restarts (in-memory only).
- Tie-breaking is deterministic using a monotonic `long startSequence` counter, not wall-clock time.
- The implementation is single-threaded by default; callers are responsible for synchronization if concurrent access is required.

### 9. Trade-offs

| Decision | Alternative | Reasoning |
|---|---|---|
| In-memory storage | Database-backed | Keeps the library simple and self-contained; satisfies exercise scope. |
| `long startSequence` for tie-breaking | `Instant`/timestamp | Deterministic, collision-free, and easy to test. |
| Plain `String`/`int` fields | `Team`/`Score` value objects | Avoids over-engineering for this small exercise. |
| One additional feature (`getMatchEvents`) | Sorter, query-by-team, pause/resume | Requirement asks for exactly one extra operation; an event log is richer in domain logic and opens future use cases. |

### 10. Testing Strategy

- Unit tests for each core operation.
- Acceptance test reproducing the provided example scenario.
- Edge-case tests for invalid scores, duplicate matches, and missing matches.
- Test that `getSummary` correctly uses `startSequence` for ties.
- Separate test class for the additional operation.

### 11. AI Usage Notes

- AI tools were used for design reasoning, code generation, and documentation drafting.
- Prompts and artifacts are recorded in `AI.md`.
