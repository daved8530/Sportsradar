package com.sportradar.scoreboard;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * In-memory implementation of {@link ScoreboardService}.
 *
 * <p>Matches are stored in a {@link java.util.LinkedHashMap} keyed by the
 * {@code homeTeam|awayTeam} pair. A separate {@link java.util.HashSet} tracks
 * all currently active team names to enforce the one-match-per-team constraint.
 * A parallel event-log map retains the full {@link MatchEvent} history for every
 * match, including finished ones, for the lifetime of this scoreboard instance.
 *
 * <p>This implementation is <strong>not thread-safe</strong>. If multiple threads
 * access the same instance concurrently, external synchronisation is required.
 */
public class InMemoryScoreboard implements ScoreboardService {

    private final Map<String, Match> matches = new LinkedHashMap<>();
    private final Map<String, List<MatchEvent>> eventLogs = new LinkedHashMap<>();
    private final Set<String> activeTeams = new HashSet<>();
    private long sequenceCounter = 0;

    @Override
    public Match startMatch(String homeTeam, String awayTeam) {
        if (homeTeam == null || homeTeam.isBlank()) {
            throw new IllegalArgumentException("Home team name must not be blank");
        }
        if (awayTeam == null || awayTeam.isBlank()) {
            throw new IllegalArgumentException("Away team name must not be blank");
        }
        if (homeTeam.equals(awayTeam)) {
            throw new IllegalArgumentException("Home and away teams must be different");
        }
        if (activeTeams.contains(homeTeam)) {
            throw new IllegalStateException("Team is already playing: " + homeTeam);
        }
        if (activeTeams.contains(awayTeam)) {
            throw new IllegalStateException("Team is already playing: " + awayTeam);
        }

        String key = matchKey(homeTeam, awayTeam);
        Match match = new Match(homeTeam, awayTeam, 0, 0, ++sequenceCounter);
        matches.put(key, match);
        activeTeams.add(homeTeam);
        activeTeams.add(awayTeam);
        List<MatchEvent> log = new ArrayList<>();
        log.add(new MatchEvent.MatchStarted(homeTeam, awayTeam, Instant.now()));
        eventLogs.put(key, log);
        return match;
    }

    @Override
    public Match updateScore(Match match, int homeScore, int awayScore) {
        if (match == null) {
            throw new IllegalArgumentException("Match must not be null");
        }
        if (homeScore < 0) {
            throw new IllegalArgumentException("Home score must not be negative");
        }
        if (awayScore < 0) {
            throw new IllegalArgumentException("Away score must not be negative");
        }

        String key = matchKey(match.homeTeam(), match.awayTeam());
        if (!matches.containsKey(key)) {
            throw new MatchNotFoundException(
                    "Match not found: " + match.homeTeam() + " vs " + match.awayTeam());
        }

        Match updated = new Match(match.homeTeam(), match.awayTeam(), homeScore, awayScore, match.startSequence());
        matches.put(key, updated);
        eventLogs.get(key).add(new MatchEvent.ScoreUpdated(match.homeTeam(), match.awayTeam(), homeScore, awayScore, Instant.now()));
        return updated;
    }

    @Override
    public void finishMatch(Match match) {
        if (match == null) {
            throw new IllegalArgumentException("Match must not be null");
        }

        String key = matchKey(match.homeTeam(), match.awayTeam());
        if (!matches.containsKey(key)) {
            throw new MatchNotFoundException(
                    "Match not found: " + match.homeTeam() + " vs " + match.awayTeam());
        }

        Match current = matches.get(key);
        eventLogs.get(key).add(new MatchEvent.MatchFinished(
                current.homeTeam(), current.awayTeam(),
                current.homeScore(), current.awayScore(),
                Instant.now()));
        matches.remove(key);
        activeTeams.remove(match.homeTeam());
        activeTeams.remove(match.awayTeam());
    }

    @Override
    public List<MatchEvent> getMatchEvents(Match match) {
        if (match == null) {
            throw new IllegalArgumentException("Match must not be null");
        }
        String key = matchKey(match.homeTeam(), match.awayTeam());
        List<MatchEvent> log = eventLogs.get(key);
        if (log == null) {
            throw new MatchNotFoundException(
                    "Match not found: " + match.homeTeam() + " vs " + match.awayTeam());
        }
        return Collections.unmodifiableList(log);
    }

    @Override
    public List<Match> getSummary() {
        return matches.values().stream()
                .sorted(Comparator.<Match, Integer>comparing(Match::totalScore, Comparator.reverseOrder())
                        .thenComparing(Match::startSequence, Comparator.reverseOrder()))
                .toList();
    }

    private String matchKey(String homeTeam, String awayTeam) {
        return homeTeam + "|" + awayTeam;
    }
}
