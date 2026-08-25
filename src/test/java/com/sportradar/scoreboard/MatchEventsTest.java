package com.sportradar.scoreboard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatchEventsTest {

    private InMemoryScoreboard scoreboard;

    @BeforeEach
    void setUp() {
        scoreboard = new InMemoryScoreboard();
    }

    @Test
    void startMatch_appendsMatchStartedEvent() {
        Match match = scoreboard.startMatch("Mexico", "Canada");

        List<MatchEvent> events = scoreboard.getMatchEvents(match);

        assertEquals(1, events.size());
        assertInstanceOf(MatchEvent.MatchStarted.class, events.get(0));
        MatchEvent.MatchStarted event = (MatchEvent.MatchStarted) events.get(0);
        assertEquals("Mexico", event.homeTeam());
        assertEquals("Canada", event.awayTeam());
        assertNotNull(event.timestamp());
    }

    @Test
    void updateScore_appendsScoreUpdatedEvent() {
        Match match = scoreboard.startMatch("Mexico", "Canada");
        scoreboard.updateScore(match, 2, 1);

        List<MatchEvent> events = scoreboard.getMatchEvents(match);

        assertEquals(2, events.size());
        assertInstanceOf(MatchEvent.ScoreUpdated.class, events.get(1));
        MatchEvent.ScoreUpdated event = (MatchEvent.ScoreUpdated) events.get(1);
        assertEquals(2, event.homeScore());
        assertEquals(1, event.awayScore());
        assertNotNull(event.timestamp());
    }

    @Test
    void finishMatch_appendsMatchFinishedEventWithFinalScores() {
        Match match = scoreboard.startMatch("Mexico", "Canada");
        match = scoreboard.updateScore(match, 3, 2);
        scoreboard.finishMatch(match);

        List<MatchEvent> events = scoreboard.getMatchEvents(match);

        assertEquals(3, events.size());
        assertInstanceOf(MatchEvent.MatchFinished.class, events.get(2));
        MatchEvent.MatchFinished event = (MatchEvent.MatchFinished) events.get(2);
        assertEquals(3, event.finalHomeScore());
        assertEquals(2, event.finalAwayScore());
        assertNotNull(event.timestamp());
    }

    @Test
    void multipleScoreUpdates_allAppearInLogInOrder() {
        Match match = scoreboard.startMatch("Mexico", "Canada");
        match = scoreboard.updateScore(match, 1, 0);
        match = scoreboard.updateScore(match, 1, 1);
        match = scoreboard.updateScore(match, 2, 1);

        List<MatchEvent> events = scoreboard.getMatchEvents(match);

        assertEquals(4, events.size());
        assertInstanceOf(MatchEvent.MatchStarted.class, events.get(0));
        assertInstanceOf(MatchEvent.ScoreUpdated.class, events.get(1));
        assertInstanceOf(MatchEvent.ScoreUpdated.class, events.get(2));
        assertInstanceOf(MatchEvent.ScoreUpdated.class, events.get(3));
        assertEquals(2, ((MatchEvent.ScoreUpdated) events.get(3)).homeScore());
        assertEquals(1, ((MatchEvent.ScoreUpdated) events.get(3)).awayScore());
    }

    @Test
    void finishedMatch_eventLogIsStillAccessible() {
        Match match = scoreboard.startMatch("Mexico", "Canada");
        scoreboard.finishMatch(match);

        List<MatchEvent> events = scoreboard.getMatchEvents(match);

        assertFalse(events.isEmpty());
        assertInstanceOf(MatchEvent.MatchFinished.class, events.get(events.size() - 1));
    }

    @Test
    void getMatchEvents_throwsForNonExistentMatch() {
        Match ghost = new Match("Ghost", "Team", 0, 0, 99L);

        assertThrows(MatchNotFoundException.class, () -> scoreboard.getMatchEvents(ghost));
    }

    @Test
    void getMatchEvents_throwsWhenMatchIsNull() {
        assertThrows(IllegalArgumentException.class, () -> scoreboard.getMatchEvents(null));
    }

    @Test
    void returnedList_isUnmodifiable() {
        Match match = scoreboard.startMatch("Mexico", "Canada");
        List<MatchEvent> events = scoreboard.getMatchEvents(match);

        assertThrows(UnsupportedOperationException.class,
                () -> events.add(new MatchEvent.MatchStarted("X", "Y", java.time.Instant.now())));
    }

    @Test
    void eventLogs_areIsolatedPerMatch() {
        Match mexico = scoreboard.startMatch("Mexico", "Canada");
        Match spain = scoreboard.startMatch("Spain", "Brazil");
        scoreboard.updateScore(mexico, 1, 0);

        assertEquals(2, scoreboard.getMatchEvents(mexico).size());
        assertEquals(1, scoreboard.getMatchEvents(spain).size());
    }
}
