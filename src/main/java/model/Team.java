package model;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Отбор от 5 до 8 играчи, първите 5 са титуляри. */
public record Team(String name, List<PlayerSeason> players) {

    private static final int MIN_PLAYERS = 5;
    private static final int MAX_PLAYERS = 8;

    public Team {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Team name is missing");
        }
        if (players == null || players.size() < MIN_PLAYERS || players.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "Team must have " + MIN_PLAYERS + " to " + MAX_PLAYERS + " players");
        }
        players = List.copyOf(players);
        requireDifferentPeople(players);
    }

    /** Сравнява playerId, защото един човек има различно id за всеки сезон. */
    private static void requireDifferentPeople(List<PlayerSeason> players) {
        Set<Integer> playerIds = new HashSet<>();
        for (PlayerSeason player : players) {
            if (!playerIds.add(player.playerId())) {
                throw new IllegalArgumentException(player.playerName() + " is in the team twice");
            }
        }
    }
}
