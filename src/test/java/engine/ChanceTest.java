package engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.PlayerSeason;
import model.TestPlayers;
import org.junit.jupiter.api.Test;

class ChanceTest {

    private static final long SEED = 42;
    private static final int TRIES = 10_000;
    private static final double TOLERANCE = 0.02;

    private final Chance chance = new Chance(SEED);
    private final List<PlayerSeason> players = TestPlayers.players(3, 1);

    @Test
    void alwaysHappensWhenPartIsTheWhole() {
        for (int i = 0; i < TRIES; i++) {
            assertTrue(chance.happens(5, 5));
        }
    }

    @Test
    void neverHappensWhenPartIsZero() {
        for (int i = 0; i < TRIES; i++) {
            assertFalse(chance.happens(0, 5));
            assertFalse(chance.happens(0, 0));
        }
    }

    @Test
    void happensAsOftenAsThePartSays() {
        int count = 0;
        for (int i = 0; i < TRIES; i++) {
            if (chance.happens(3, 10)) {
                count++;
            }
        }

        assertEquals(0.3, (double) count / TRIES, TOLERANCE);
    }

    @Test
    void picksPlayersAccordingToTheirWeight() {
        int thirdPlayer = 0;
        for (int i = 0; i < TRIES; i++) {
            // тежестта е id - 1, тоест 0, 1 и 2
            PlayerSeason picked = chance.pick(players, player -> player.id() - 1);
            assertNotEquals(1, picked.id());
            if (picked.id() == 3) {
                thirdPlayer++;
            }
        }

        assertEquals(2.0 / 3, (double) thirdPlayer / TRIES, TOLERANCE);
    }

    @Test
    void picksAnyoneWhenAllWeightsAreZero() {
        Set<PlayerSeason> picked = new HashSet<>();
        for (int i = 0; i < TRIES; i++) {
            picked.add(chance.pick(players, player -> 0));
        }

        assertEquals(3, picked.size());
    }

    @Test
    void sameSeedGivesSameResults() {
        Chance other = new Chance(SEED);

        for (int i = 0; i < TRIES; i++) {
            assertEquals(chance.happens(1, 2), other.happens(1, 2));
        }
    }
}
