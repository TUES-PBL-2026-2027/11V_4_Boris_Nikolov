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
}
