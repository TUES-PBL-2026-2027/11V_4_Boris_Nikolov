package model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class GameEventTest {

    private final PlayerSeason player = TestPlayers.player(1, 1);

    @Test
    void acceptsShotsForTwoAndThree() {
        assertDoesNotThrow(() -> event(EventType.SHOT, player, 2));
        assertDoesNotThrow(() -> event(EventType.SHOT, player, 3));
    }

    @Test
    void rejectsShotForOneOrFour() {
        assertThrows(IllegalArgumentException.class, () -> event(EventType.SHOT, player, 1));
        assertThrows(IllegalArgumentException.class, () -> event(EventType.SHOT, player, 4));
    }

    @Test
    void acceptsOnlyOnePointForFreeThrow() {
        assertDoesNotThrow(() -> event(EventType.FREE_THROW, player, 1));
        assertThrows(IllegalArgumentException.class, () -> event(EventType.FREE_THROW, player, 2));
    }

    @Test
    void rejectsPointsForRebound() {
        assertDoesNotThrow(() -> event(EventType.REBOUND, player, 0));
        assertThrows(IllegalArgumentException.class, () -> event(EventType.REBOUND, player, 2));
    }

    @Test
    void onlyPeriodEndCanBeWithoutPlayer() {
        assertDoesNotThrow(() -> event(EventType.PERIOD_END, null, 0));
        assertThrows(IllegalArgumentException.class, () -> event(EventType.REBOUND, null, 0));
    }

    @Test
    void rejectsMissingType() {
        assertThrows(IllegalArgumentException.class, () -> event(null, player, 0));
    }

    @Test
    void rejectsImpossibleTime() {
        assertThrows(IllegalArgumentException.class,
                () -> new GameEvent(0, 100, EventType.REBOUND, player, null, 0, false));
        assertThrows(IllegalArgumentException.class,
                () -> new GameEvent(1, -1, EventType.REBOUND, player, null, 0, false));
    }

    private GameEvent event(EventType type, PlayerSeason player, int shotValue) {
        return new GameEvent(1, 100, type, player, null, shotValue, false);
    }
}
