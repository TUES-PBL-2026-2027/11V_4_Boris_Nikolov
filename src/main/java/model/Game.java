package model;

import java.util.List;

/** Изигран мач: двата отбора и всичко, което се е случило, подредено по време. */
public record Game(Team homeTeam, Team awayTeam, long seed, List<GameEvent> events) {

    public Game {
        if (homeTeam == null || awayTeam == null) {
            throw new IllegalArgumentException("Game needs two teams");
        }
        if (events == null) {
            throw new IllegalArgumentException("Events are missing");
        }
        requireNoSharedPlayers(homeTeam, awayTeam);
        events = List.copyOf(events);
    }

    /** Един и същ играч от един и същ сезон не може да е и в двата отбора. */
    private static void requireNoSharedPlayers(Team homeTeam, Team awayTeam) {
        for (PlayerSeason home : homeTeam.players()) {
            for (PlayerSeason away : awayTeam.players()) {
                if (home.id() == away.id()) {
                    throw new IllegalArgumentException(home.playerName() + " is in both teams");
                }
            }
        }
    }
}
