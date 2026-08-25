package com.sportradar.scoreboard;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// SDD §4.1 Data Model — unit tests for the immutable Match entity
class MatchTest {

    @Test
    void fieldsAreAccessible() {
        Match match = new Match("Mexico", "Canada", 2, 3, 1L);

        assertEquals("Mexico", match.homeTeam());
        assertEquals("Canada", match.awayTeam());
        assertEquals(2, match.homeScore());
        assertEquals(3, match.awayScore());
        assertEquals(1L, match.startSequence());
    }

    @Test
    void totalScoreIsSumOfHomeAndAwayScores() {
        Match match = new Match("Mexico", "Canada", 4, 5, 1L);

        assertEquals(9, match.totalScore());
    }

    @Test
    void totalScoreIsZeroForInitialMatch() {
        Match match = new Match("Mexico", "Canada", 0, 0, 1L);

        assertEquals(0, match.totalScore());
    }

    @Test
    void recordsAreImmutable() {
        Match match = new Match("Mexico", "Canada", 0, 0, 1L);

        Match updated = new Match(match.homeTeam(), match.awayTeam(), 1, 2, match.startSequence());

        assertEquals(0, match.homeScore());
        assertEquals(0, match.awayScore());
        assertEquals(1, updated.homeScore());
        assertEquals(2, updated.awayScore());
    }

    @Test
    void equalityDependsOnAllComponents() {
        Match first = new Match("Mexico", "Canada", 2, 3, 1L);
        Match same = new Match("Mexico", "Canada", 2, 3, 1L);
        Match differentSequence = new Match("Mexico", "Canada", 2, 3, 2L);

        assertEquals(first, same);
        assertEquals(first.hashCode(), same.hashCode());
        assertNotEquals(first, differentSequence);
    }

    @Test
    void toStringContainsMatchDetails() {
        Match match = new Match("Mexico", "Canada", 1, 2, 3L);

        String text = match.toString();

        assertTrue(text.contains("Mexico"));
        assertTrue(text.contains("Canada"));
        assertTrue(text.contains("1") || text.contains("2") || text.contains("3"));
    }
}
