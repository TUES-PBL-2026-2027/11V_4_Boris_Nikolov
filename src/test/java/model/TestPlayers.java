package model;

import java.util.ArrayList;
import java.util.List;

/** Готови играчи за тестовете, за да не се изписват всеки път. */
public class TestPlayers {

    public static PlayerStats stats() {
        return new PlayerStats(82, 36.0, 20.0, 5.0, 6.0, 0.52, 0.38, 0.85,
                1.5, 4.5, 5.0, 1.5, 0.5, 2.5, 25.0);
    }

    public static PlayerSeason player(int id, int playerId) {
        return player(id, playerId, stats());
    }

    public static PlayerSeason player(int id, int playerId, PlayerStats stats) {
        return new PlayerSeason(id, playerId, "Player " + playerId, 1995, "Chicago Bulls", "SG", stats);
    }

    /** Различни играчи с поредни номера, като първият е firstId. */
    public static List<PlayerSeason> players(int count, int firstId) {
        List<PlayerSeason> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(player(firstId + i, firstId + i));
        }
        return players;
    }
}
