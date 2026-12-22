package repository;

import java.util.List;
import model.Team;

/** Достъп до отборите, които потребителят сам е сглобил. */
public interface TeamRepository {

    void save(Team team);

    List<Team> findAll();
}
