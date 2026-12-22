package repository;

import java.util.List;
import model.PlayerSeason;

/** Достъп до играчите и статистиките им. */
public interface PlayerRepository {

    List<Integer> findSeasons();

    List<String> findTeamNames(int seasonStartYear);

    List<PlayerSeason> findByTeam(String teamName, int seasonStartYear);
}
