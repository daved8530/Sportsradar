package com.sportradar.scoreboard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// SDD §7 Ordering Logic — full acceptance test reproducing the provided example scenario
class ScoreboardAcceptanceTest {

    private InMemoryScoreboard scoreboard;

    @BeforeEach
    void setUp() {
        scoreboard = new InMemoryScoreboard();
    }

    @Test
    void exampleScenario_ordersByTotalScoreThenStartSequenceDescending() {
        // SDD §7 — example scenario: five matches started, then updated
        Match mexico = scoreboard.startMatch("Mexico", "Canada");
        Match spain = scoreboard.startMatch("Spain", "Brazil");
        Match germany = scoreboard.startMatch("Germany", "France");
        Match uruguay = scoreboard.startMatch("Uruguay", "Italy");
        Match argentina = scoreboard.startMatch("Argentina", "Australia");

        scoreboard.updateScore(mexico, 0, 5);
        scoreboard.updateScore(spain, 10, 2);
        scoreboard.updateScore(germany, 2, 2);
        scoreboard.updateScore(uruguay, 6, 6);
        scoreboard.updateScore(argentina, 3, 1);

        List<Match> summary = scoreboard.getSummary();

        // SDD §7 — expected ordering
        assertEquals(5, summary.size());
        assertMatch(summary.get(0), "Uruguay", "Italy", 6, 6);
        assertMatch(summary.get(1), "Spain", "Brazil", 10, 2);
        assertMatch(summary.get(2), "Mexico", "Canada", 0, 5);
        assertMatch(summary.get(3), "Argentina", "Australia", 3, 1);
        assertMatch(summary.get(4), "Germany", "France", 2, 2);
    }

    private void assertMatch(Match match, String home, String away, int homeScore, int awayScore) {
        assertEquals(home, match.homeTeam());
        assertEquals(away, match.awayTeam());
        assertEquals(homeScore, match.homeScore());
        assertEquals(awayScore, match.awayScore());
    }
}
