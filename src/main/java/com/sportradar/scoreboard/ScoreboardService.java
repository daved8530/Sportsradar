package com.sportradar.scoreboard;

import java.util.List;

/**
 * Public API for the Live Football World Cup Scoreboard.
 *
 * <p>Manages a collection of in-progress matches. All operations are synchronous
 * and this interface is not thread-safe by default; callers are responsible for
 * external synchronisation if concurrent access is required.
 */
public interface ScoreboardService {

    /**
     * Starts a new match between two teams with an initial score of 0–0.
     *
     * @param homeTeam case-sensitive name of the home team
     * @param awayTeam case-sensitive name of the away team
     * @return the newly created {@link Match}
     * @throws IllegalArgumentException if either team name is blank or both names are equal
     * @throws IllegalStateException    if either team is already involved in an in-progress match
     */
    Match startMatch(String homeTeam, String awayTeam);

    /**
     * Updates the score of an in-progress match.
     *
     * <p>Because {@link Match} is immutable, a new instance reflecting the updated scores
     * is created and returned. Callers should use the returned reference for subsequent
     * operations.
     *
     * @param match     the match to update (identified by its home/away team pair)
     * @param homeScore new home team score (non-negative)
     * @param awayScore new away team score (non-negative)
     * @return a new {@link Match} instance with the updated scores
     * @throws IllegalArgumentException if {@code match} is null or either score is negative
     * @throws MatchNotFoundException   if the match is not currently in progress
     */
    Match updateScore(Match match, int homeScore, int awayScore);

    /**
     * Finishes a match and removes it from the scoreboard.
     *
     * <p>Both teams become available to participate in new matches after this call.
     *
     * @param match the match to finish (identified by its home/away team pair)
     * @throws IllegalArgumentException if {@code match} is null
     * @throws MatchNotFoundException   if the match is not currently in progress
     */
    void finishMatch(Match match);

    /**
     * Returns the chronological, append-only event log for the specified match.
     *
     * <p>Events are recorded for every state change: {@link MatchEvent.MatchStarted},
     * {@link MatchEvent.ScoreUpdated}, and {@link MatchEvent.MatchFinished}. Finished matches
     * retain their event log for a fixed retention period after the scoreboard is created.
     *
     * @param match the match whose event log is requested (identified by its home/away team pair)
     * @return an unmodifiable, chronologically ordered list of events
     * @throws IllegalArgumentException if {@code match} is null
     * @throws MatchNotFoundException   if no event log exists for the given match
     */
    List<MatchEvent> getMatchEvents(Match match);

    /**
     * Returns all in-progress matches ordered by:
     * <ol>
     *   <li>Total score (home + away) descending.</li>
     *   <li>Start sequence descending (most recently started match first) when total scores are equal.</li>
     * </ol>
     *
     * @return an unmodifiable, sorted list of in-progress matches; empty if no matches are active
     */
    List<Match> getSummary();
}
