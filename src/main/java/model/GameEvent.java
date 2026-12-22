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
}
