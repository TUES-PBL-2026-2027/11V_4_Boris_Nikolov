package model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class TeamTest {

    @Test
    void acceptsFiveToEightPlayers() {
        assertDoesNotThrow(() -> new Team("Bulls", TestPlayers.players(5, 1)));
        assertDoesNotThrow(() -> new Team("Bulls", TestPlayers.players(8, 1)));
    }

    @Test
    void rejectsFourPlayers() {
        assertThrows(IllegalArgumentException.class, () -> new Team("Bulls", TestPlayers.players(4, 1)));
    }

    @Test
    void rejectsNinePlayers() {
        assertThrows(IllegalArgumentException.class, () -> new Team("Bulls", TestPlayers.players(9, 1)));
    }

    @Test
    void rejectsSamePersonFromTwoSeasons() {
        List<PlayerSeason> players = TestPlayers.players(5, 1);
        players.add(TestPlayers.player(100, 1)); // друг сезон (id 100), но същият човек (playerId 1)

        assertThrows(IllegalArgumentException.class, () -> new Team("Dream Team", players));
    }

    @Test
    void rejectsMissingName() {
        assertThrows(IllegalArgumentException.class, () -> new Team(" ", TestPlayers.players(5, 1)));
    }

    @Test
    void rejectsMissingPlayers() {
        assertThrows(IllegalArgumentException.class, () -> new Team("Bulls", null));
    }

    @Test
    void doesNotChangeWhenTheOriginalListChanges() {
        List<PlayerSeason> players = TestPlayers.players(5, 1);
        Team team = new Team("Bulls", players);

        players.clear();

        assertEquals(5, team.players().size());
    }
}
