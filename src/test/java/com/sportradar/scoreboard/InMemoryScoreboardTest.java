package com.sportradar.scoreboard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryScoreboardTest {

    private InMemoryScoreboard scoreboard;

    @BeforeEach
    void setUp() {
        scoreboard = new InMemoryScoreboard();
    }

    @Nested
    class StartMatch {

        @Test
        void returnsMatchWithInitialScoreOfZeroZero() {
            Match match = scoreboard.startMatch("Mexico", "Canada");

            assertEquals("Mexico", match.homeTeam());
            assertEquals("Canada", match.awayTeam());
            assertEquals(0, match.homeScore());
            assertEquals(0, match.awayScore());
        }

        @Test
        void assignsIncreasingStartSequence() {
            Match first = scoreboard.startMatch("Mexico", "Canada");
            Match second = scoreboard.startMatch("Spain", "Brazil");

            assertTrue(first.startSequence() < second.startSequence());
        }

        @Test
        void throwsWhenHomeTeamIsAlreadyPlaying() {
            scoreboard.startMatch("Mexico", "Canada");

            assertThrows(IllegalStateException.class, () -> scoreboard.startMatch("Mexico", "Brazil"));
        }

        @Test
        void throwsWhenAwayTeamIsAlreadyPlaying() {
            scoreboard.startMatch("Mexico", "Canada");

            assertThrows(IllegalStateException.class, () -> scoreboard.startMatch("Spain", "Canada"));
        }

        @Test
        void throwsWhenSameMatchPairAlreadyInProgress() {
            scoreboard.startMatch("Mexico", "Canada");

            assertThrows(IllegalStateException.class, () -> scoreboard.startMatch("Mexico", "Canada"));
        }

        @Test
        void throwsWhenHomeAndAwayTeamAreTheSame() {
            assertThrows(IllegalArgumentException.class, () -> scoreboard.startMatch("Mexico", "Mexico"));
        }

        @Test
        void throwsWhenHomeTeamIsBlank() {
            assertThrows(IllegalArgumentException.class, () -> scoreboard.startMatch("  ", "Canada"));
        }

        @Test
        void throwsWhenAwayTeamIsBlank() {
            assertThrows(IllegalArgumentException.class, () -> scoreboard.startMatch("Mexico", "  "));
        }

        @Test
        void teamNamesAreCaseSensitive() {
            scoreboard.startMatch("Mexico", "Canada");

            assertDoesNotThrow(() -> scoreboard.startMatch("mexico", "brazil"));
        }
    }

    @Nested
    class UpdateScore {

        @Test
        void updatesScoreAndReturnsNewMatchInstance() {
            Match match = scoreboard.startMatch("Mexico", "Canada");

            Match updated = scoreboard.updateScore(match, 1, 3);

            assertEquals(1, updated.homeScore());
            assertEquals(3, updated.awayScore());
            assertNotSame(match, updated);
        }

        @Test
        void preservesTeamsAndStartSequence() {
            Match match = scoreboard.startMatch("Mexico", "Canada");

            Match updated = scoreboard.updateScore(match, 2, 1);

            assertEquals(match.homeTeam(), updated.homeTeam());
            assertEquals(match.awayTeam(), updated.awayTeam());
            assertEquals(match.startSequence(), updated.startSequence());
        }

        @Test
        void throwsForNegativeHomeScore() {
            Match match = scoreboard.startMatch("Mexico", "Canada");

            assertThrows(IllegalArgumentException.class, () -> scoreboard.updateScore(match, -1, 0));
        }

        @Test
        void throwsForNegativeAwayScore() {
            Match match = scoreboard.startMatch("Mexico", "Canada");

            assertThrows(IllegalArgumentException.class, () -> scoreboard.updateScore(match, 0, -1));
        }

        @Test
        void throwsForNonExistentMatch() {
            Match ghost = new Match("Ghost", "Team", 0, 0, 99L);

            assertThrows(MatchNotFoundException.class, () -> scoreboard.updateScore(ghost, 1, 0));
        }

        @Test
        void throwsWhenMatchIsNull() {
            assertThrows(IllegalArgumentException.class, () -> scoreboard.updateScore(null, 1, 0));
        }

        @Test
        void acceptsZeroScores() {
            Match match = scoreboard.startMatch("Mexico", "Canada");

            assertDoesNotThrow(() -> scoreboard.updateScore(match, 0, 0));
        }

        @Test
        void throwsForFinishedMatch() {
            Match match = scoreboard.startMatch("Mexico", "Canada");
            scoreboard.finishMatch(match);

            assertThrows(MatchNotFoundException.class, () -> scoreboard.updateScore(match, 1, 0));
        }

        @Test
        void updatedMatchIsReflectedInSummary() {
            Match match = scoreboard.startMatch("Mexico", "Canada");
            scoreboard.updateScore(match, 3, 2);

            Match inSummary = scoreboard.getSummary().get(0);
            assertEquals(3, inSummary.homeScore());
            assertEquals(2, inSummary.awayScore());
        }
    }

    @Nested
    class FinishMatch {

        @Test
        void removesMatchFromScoreboard() {
            Match match = scoreboard.startMatch("Mexico", "Canada");

            scoreboard.finishMatch(match);

            assertTrue(scoreboard.getSummary().isEmpty());
        }

        @Test
        void throwsForNonExistentMatch() {
            Match ghost = new Match("Ghost", "Team", 0, 0, 99L);

            assertThrows(MatchNotFoundException.class, () -> scoreboard.finishMatch(ghost));
        }

        @Test
        void throwsWhenMatchIsNull() {
            assertThrows(IllegalArgumentException.class, () -> scoreboard.finishMatch(null));
        }

        @Test
        void allowsTeamToPlayAgainAfterMatchIsFinished() {
            Match match = scoreboard.startMatch("Mexico", "Canada");
            scoreboard.finishMatch(match);

            assertDoesNotThrow(() -> scoreboard.startMatch("Mexico", "Brazil"));
        }

        @Test
        void removesOnlyTheFinishedMatch() {
            Match first = scoreboard.startMatch("Mexico", "Canada");
            scoreboard.startMatch("Spain", "Brazil");

            scoreboard.finishMatch(first);

            List<Match> summary = scoreboard.getSummary();
            assertEquals(1, summary.size());
            assertEquals("Spain", summary.get(0).homeTeam());
        }
    }

    @Nested
    class GetSummary {

        @Test
        void returnsEmptyListWhenNoMatchesAreInProgress() {
            assertTrue(scoreboard.getSummary().isEmpty());
        }

        @Test
        void ordersByTotalScoreDescending() {
            Match low = scoreboard.startMatch("Germany", "France");
            scoreboard.updateScore(low, 1, 1);

            Match high = scoreboard.startMatch("Spain", "Brazil");
            scoreboard.updateScore(high, 4, 0);

            List<Match> summary = scoreboard.getSummary();
            assertEquals("Spain", summary.get(0).homeTeam());
            assertEquals("Germany", summary.get(1).homeTeam());
        }

        @Test
        void ordersByStartSequenceDescendingWhenTotalScoresAreTied() {
            Match first = scoreboard.startMatch("Germany", "France");
            scoreboard.updateScore(first, 2, 2);

            Match second = scoreboard.startMatch("Argentina", "Australia");
            scoreboard.updateScore(second, 3, 1);

            List<Match> summary = scoreboard.getSummary();
            assertEquals("Argentina", summary.get(0).homeTeam());
            assertEquals("Germany", summary.get(1).homeTeam());
        }

        @Test
        void returnsUnmodifiableList() {
            scoreboard.startMatch("Mexico", "Canada");
            List<Match> summary = scoreboard.getSummary();

            assertThrows(UnsupportedOperationException.class, summary::clear);
        }

        @Test
        void acceptanceScenario() {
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

            assertEquals(5, summary.size());
            assertEquals("Uruguay", summary.get(0).homeTeam());
            assertEquals("Italy", summary.get(0).awayTeam());
            assertEquals("Spain", summary.get(1).homeTeam());
            assertEquals("Brazil", summary.get(1).awayTeam());
            assertEquals("Mexico", summary.get(2).homeTeam());
            assertEquals("Canada", summary.get(2).awayTeam());
            assertEquals("Argentina", summary.get(3).homeTeam());
            assertEquals("Australia", summary.get(3).awayTeam());
            assertEquals("Germany", summary.get(4).homeTeam());
            assertEquals("France", summary.get(4).awayTeam());
        }
    }
}
