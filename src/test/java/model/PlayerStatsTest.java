package model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PlayerStatsTest {

    @Test
    void acceptsPercentagesOfExactlyZeroAndOne() {
        assertDoesNotThrow(() -> statsWithPercentages(0, 0, 0));
        assertDoesNotThrow(() -> statsWithPercentages(1, 1, 1));
    }

    @Test
    void rejectsPercentageAboveOne() {
        assertThrows(IllegalArgumentException.class, () -> statsWithPercentages(1.01, 0.3, 0.8));
        assertThrows(IllegalArgumentException.class, () -> statsWithPercentages(0.5, 1.01, 0.8));
        assertThrows(IllegalArgumentException.class, () -> statsWithPercentages(0.5, 0.3, 1.01));
    }

    @Test
    void rejectsNegativePercentage() {
        assertThrows(IllegalArgumentException.class, () -> statsWithPercentages(0.5, -0.01, 0.8));
    }

    /** 0 вкарани / 0 опита в Java дава NaN, а не 0. */
    @Test
    void rejectsPercentageThatIsNotANumber() {
        assertThrows(IllegalArgumentException.class, () -> statsWithPercentages(0.5, 0.0 / 0.0, 0.8));
    }

    @Test
    void rejectsPlayerWithoutGames() {
        assertThrows(IllegalArgumentException.class, () -> statsWithAttempts(0, 20, 5));
    }

    @Test
    void rejectsNegativeAverage() {
        assertThrows(IllegalArgumentException.class, () -> statsWithAttempts(82, 20, -0.1));
    }

    @Test
    void acceptsPlayerWhoOnlyShootsThrees() {
        assertDoesNotThrow(() -> statsWithAttempts(82, 5, 5));
    }

    @Test
    void rejectsMoreThreesThanAllShots() {
        assertThrows(IllegalArgumentException.class, () -> statsWithAttempts(82, 5, 5.1));
    }

    private PlayerStats statsWithPercentages(double twoPoint, double threePoint, double freeThrow) {
        return new PlayerStats(82, 36, 20, 5, 6, twoPoint, threePoint, freeThrow,
                1.5, 4.5, 5, 1.5, 0.5, 2.5, 25);
    }

    private PlayerStats statsWithAttempts(int games, double fieldGoalAttempts, double threePointAttempts) {
        return new PlayerStats(games, 36, fieldGoalAttempts, threePointAttempts, 6, 0.5, 0.4, 0.8,
                1.5, 4.5, 5, 1.5, 0.5, 2.5, 25);
    }
}
