package model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PlayerSeasonTest {

    @Test
    void acceptsFirstSeasonWithThreePointers() {
        assertDoesNotThrow(() -> playerSeason("Larry Bird", 1979, "Boston Celtics", TestPlayers.stats()));
    }

    @Test
    void rejectsSeasonBeforeThreePointers() {
        assertThrows(IllegalArgumentException.class,
                () -> playerSeason("Larry Bird", 1978, "Boston Celtics", TestPlayers.stats()));
    }

    @Test
    void rejectsMissingPlayerName() {
        assertThrows(IllegalArgumentException.class,
                () -> playerSeason(" ", 1995, "Chicago Bulls", TestPlayers.stats()));
        assertThrows(IllegalArgumentException.class,
                () -> playerSeason(null, 1995, "Chicago Bulls", TestPlayers.stats()));
    }

    @Test
    void rejectsMissingTeamName() {
        assertThrows(IllegalArgumentException.class,
                () -> playerSeason("Michael Jordan", 1995, "", TestPlayers.stats()));
    }

    @Test
    void rejectsMissingStats() {
        assertThrows(IllegalArgumentException.class,
                () -> playerSeason("Michael Jordan", 1995, "Chicago Bulls", null));
    }

    private PlayerSeason playerSeason(String name, int startYear, String teamName, PlayerStats stats) {
        return new PlayerSeason(1, 1, name, startYear, teamName, "SG", stats);
    }
}
