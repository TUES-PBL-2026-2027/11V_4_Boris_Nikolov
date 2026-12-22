package model;

/** Статистиката на играч за един сезон, средно на мач. Процентите са от 0 до 1. */
public record PlayerStats(
        int games,
        double minutes,
        double fieldGoalAttempts,
        double threePointAttempts,
        double freeThrowAttempts,
        double twoPointPercentage,
        double threePointPercentage,
        double freeThrowPercentage,
        double offensiveRebounds,
        double defensiveRebounds,
        double assists,
        double steals,
        double blocks,
        double turnovers,
        double points) {
}
