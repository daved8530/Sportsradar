package com.sportradar.scoreboard;

/**
 * Immutable domain entity representing a single in-progress football match.
 *
 * <p>A new instance is created on each score update to preserve immutability.
 * The {@code startSequence} is a monotonically increasing counter assigned at match
 * creation and is used as a deterministic tie-breaker when two matches share the same
 * total score in the scoreboard summary.
 *
 * @param homeTeam      case-sensitive name of the home team
 * @param awayTeam      case-sensitive name of the away team
 * @param homeScore     current score of the home team (non-negative)
 * @param awayScore     current score of the away team (non-negative)
 * @param startSequence monotonic sequence number assigned when the match was started
 */
public record Match(String homeTeam, String awayTeam, int homeScore, int awayScore, long startSequence) {

    /**
     * Returns the sum of {@code homeScore} and {@code awayScore}.
     *
     * @return combined total score of both teams
     */
    public int totalScore() {
        return homeScore + awayScore;
    }
}
