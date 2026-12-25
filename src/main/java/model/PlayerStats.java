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

    public PlayerStats {
        if (games < 1) {
            throw new IllegalArgumentException("Games must be at least 1: " + games);
        }
        requireNotNegative("Minutes", minutes);
        requireNotNegative("Field goal attempts", fieldGoalAttempts);
        requireNotNegative("Three point attempts", threePointAttempts);
        requireNotNegative("Free throw attempts", freeThrowAttempts);
        requireNotNegative("Offensive rebounds", offensiveRebounds);
        requireNotNegative("Defensive rebounds", defensiveRebounds);
        requireNotNegative("Assists", assists);
        requireNotNegative("Steals", steals);
        requireNotNegative("Blocks", blocks);
        requireNotNegative("Turnovers", turnovers);
        requireNotNegative("Points", points);
        requirePercentage("Two point percentage", twoPointPercentage);
        requirePercentage("Three point percentage", threePointPercentage);
        requirePercentage("Free throw percentage", freeThrowPercentage);
        if (threePointAttempts > fieldGoalAttempts) {
            throw new IllegalArgumentException("Three point attempts cannot be more than all field goal attempts");
        }
    }

    private static void requireNotNegative(String name, double value) {
        if (value < 0) {
            throw new IllegalArgumentException(name + " cannot be negative: " + value);
        }
    }

    private static void requirePercentage(String name, double value) {
        boolean valid = value >= 0 && value <= 1;
        if (!valid) {
            throw new IllegalArgumentException(name + " must be between 0 and 1: " + value);
        }
    }
}
