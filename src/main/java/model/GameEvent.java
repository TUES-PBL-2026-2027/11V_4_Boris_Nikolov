package model;

/**
 * Едно събитие от мача.
 * otherPlayer е асистентът, крадецът или играчът, който излиза, и е null, когато няма такъв.
 * shotValue е 1, 2 или 3 при стрелба и 0 при всички останали събития.
 */
public record GameEvent(
        int period,
        int secondsLeft,
        EventType type,
        PlayerSeason player,
        PlayerSeason otherPlayer,
        int shotValue,
        boolean made) {

    public GameEvent {
        if (period < 1) {
            throw new IllegalArgumentException("Period must be at least 1: " + period);
        }
        if (secondsLeft < 0) {
            throw new IllegalArgumentException("Seconds left cannot be negative: " + secondsLeft);
        }
        if (type == null) {
            throw new IllegalArgumentException("Event type is missing");
        }
        if (player == null && type != EventType.PERIOD_END) {
            throw new IllegalArgumentException("Player is missing for " + type);
        }
        if (!isValidShotValue(type, shotValue)) {
            throw new IllegalArgumentException("Wrong shot value for " + type + ": " + shotValue);
        }
    }

    private static boolean isValidShotValue(EventType type, int shotValue) {
        if (type == EventType.SHOT) {
            return shotValue == 2 || shotValue == 3;
        }
        if (type == EventType.FREE_THROW) {
            return shotValue == 1;
        }
        return shotValue == 0;
    }
}
