package model;

import java.util.List;

/** Изигран мач: двата отбора и всичко, което се е случило, подредено по време. */
public record Game(Team homeTeam, Team awayTeam, long seed, List<GameEvent> events) {
}
