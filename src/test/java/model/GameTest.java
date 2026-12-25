package model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GameTest {

    private static final long SEED = 42;

    private final Team home = new Team("Bulls", TestPlayers.players(5, 1));
    private final Team away = new Team("Warriors", TestPlayers.players(5, 11));

    @Test
    void rejectsMissingTeam() {
        assertThrows(IllegalArgumentException.class, () -> new Game(null, away, SEED, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Game(home, null, SEED, List.of()));
    }

    @Test
    void rejectsMissingEvents() {
        assertThrows(IllegalArgumentException.class, () -> new Game(home, away, SEED, null));
    }

    @Test
    void rejectsSamePlayerSeasonInBothTeams() {
        List<PlayerSeason> players = TestPlayers.players(4, 11);
        players.add(TestPlayers.player(1, 1)); // играе и за home
        Team other = new Team("Dream Team", players);

        assertThrows(IllegalArgumentException.class, () -> new Game(home, other, SEED, List.of()));
    }

    @Test
    void acceptsSamePersonFromDifferentSeasonsInBothTeams() {
        List<PlayerSeason> players = TestPlayers.players(4, 11);
        players.add(TestPlayers.player(100, 1)); // същият човек, но от друг сезон
        Team other = new Team("Dream Team", players);

        assertDoesNotThrow(() -> new Game(home, other, SEED, List.of()));
    }

    @Test
    void doesNotChangeWhenTheOriginalListChanges() {
        List<GameEvent> events = new ArrayList<>();
        events.add(new GameEvent(1, 0, EventType.PERIOD_END, null, null, 0, false));
        Game game = new Game(home, away, SEED, events);

        events.clear();

        assertEquals(1, game.events().size());
    }
}
