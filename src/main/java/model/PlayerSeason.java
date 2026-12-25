package model;

/**
 * Играч в точно определен сезон, например Джордан през 1995-96.
 * id е различно за всеки сезон, а playerId е едно и също за човека.
 */
public record PlayerSeason(
        int id,
        int playerId,
        String playerName,
        int seasonStartYear,
        String teamName,
        String position,
        PlayerStats stats) {

    /** Сезон 1979-80 е първият с тройки в НБА. */
    private static final int FIRST_SEASON = 1979;

    public PlayerSeason {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("Player name is missing");
        }
        if (teamName == null || teamName.isBlank()) {
            throw new IllegalArgumentException("Team name is missing");
        }
        if (seasonStartYear < FIRST_SEASON) {
            throw new IllegalArgumentException("Season must be " + FIRST_SEASON + " or later: " + seasonStartYear);
        }
        if (stats == null) {
            throw new IllegalArgumentException("Stats are missing for " + playerName);
        }
    }
}
