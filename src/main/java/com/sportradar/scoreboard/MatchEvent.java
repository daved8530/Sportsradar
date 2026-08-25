package com.sportradar.scoreboard;

import java.time.Instant;

/**
 * Sealed hierarchy representing a single immutable domain event emitted by the scoreboard.
 *
 * <p>Every successful state-changing operation ({@code startMatch}, {@code updateScore},
 * {@code finishMatch}) appends one concrete subtype to the match's append-only event log,
 * providing a full audit trail of the match lifecycle.
 *
 * <p>Permitted subtypes:
 * <ul>
 *   <li>{@link MatchStarted} — emitted when a new match is registered.</li>
 *   <li>{@link ScoreUpdated} — emitted each time the score is changed.</li>
 *   <li>{@link MatchFinished} — emitted when the match is removed from the scoreboard.</li>
 * </ul>
 */
public sealed interface MatchEvent permits MatchEvent.MatchStarted, MatchEvent.ScoreUpdated, MatchEvent.MatchFinished {

    /**
     * Returns the wall-clock instant at which this event was recorded.
     *
     * @return event timestamp, never {@code null}
     */
    Instant timestamp();

    /**
     * Emitted when a new match is registered on the scoreboard with an initial score of 0–0.
     *
     * @param homeTeam  name of the home team
     * @param awayTeam  name of the away team
     * @param timestamp when the match was started
     */
    record MatchStarted(String homeTeam, String awayTeam, Instant timestamp) implements MatchEvent {}

    /**
     * Emitted each time the score of an in-progress match is updated.
     *
     * @param homeTeam  name of the home team
     * @param awayTeam  name of the away team
     * @param homeScore updated home team score
     * @param awayScore updated away team score
     * @param timestamp when the score was updated
     */
    record ScoreUpdated(String homeTeam, String awayTeam, int homeScore, int awayScore, Instant timestamp) implements MatchEvent {}

    /**
     * Emitted when a match is finished and removed from the scoreboard.
     *
     * @param homeTeam       name of the home team
     * @param awayTeam       name of the away team
     * @param finalHomeScore final home team score at the time of finishing
     * @param finalAwayScore final away team score at the time of finishing
     * @param timestamp      when the match was finished
     */
    record MatchFinished(String homeTeam, String awayTeam, int finalHomeScore, int finalAwayScore, Instant timestamp) implements MatchEvent {}
}
