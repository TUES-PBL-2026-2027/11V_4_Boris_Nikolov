package engine;

import java.util.List;
import java.util.Map;
import model.PlayerSeason;
import model.Team;

/** Решава кои петима от отбора са на терена в даден момент. */
public interface RotationStrategy {

    List<PlayerSeason> chooseLineup(
            Team team, Map<PlayerSeason, Integer> secondsPlayed, int elapsedSeconds);
}
