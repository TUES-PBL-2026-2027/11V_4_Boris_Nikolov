package engine;

import java.util.List;
import java.util.Random;
import java.util.function.ToDoubleFunction;
import model.PlayerSeason;

/** Всички случайни решения в мача. С еднакъв seed решенията винаги са същите. */
public class Chance {

    private final Random random;

    public Chance(long seed) {
        this.random = new Random(seed);
    }

    /** Случва се средно part пъти от whole, например 4 от 10. */
    public boolean happens(double part, double whole) {
        return random.nextDouble() * whole < part;
    }

    /** Избира играч. Който има два пъти по-голяма тежест, е избиран два пъти по-често. */
    public PlayerSeason pick(List<PlayerSeason> players, ToDoubleFunction<PlayerSeason> weight) {
        double total = 0;
        for (PlayerSeason player : players) {
            total += weight.applyAsDouble(player);
        }

        double target = random.nextDouble() * total;
        for (PlayerSeason player : players) {
            target -= weight.applyAsDouble(player);
            if (target < 0) {
                return player;
            }
        }
        // дотук се стига, когато всички тежести са 0: тогава шансовете са равни
        return players.get(random.nextInt(players.size()));
    }
}
