package repository;

import model.Game;

/** Достъп до изиграните мачове. */
public interface GameRepository {

    /** Записва мача и връща номера му в базата. */
    int save(Game game);

    Game findById(int id);
}
