package engine;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;
import model.EventType;
import model.GameEvent;
import model.PlayerSeason;
import model.PlayerStats;

/**
 * Една атака. Завършва със загубена топка, с фал и наказателни или със стрелба.
 * След борба в нападение същият отбор започва нова атака.
 */
public class Possession {

    private static final int PLAYERS_ON_COURT = 5;
    private static final int FREE_THROWS_PER_FOUL = 2;

    private final Chance chance;
    private final List<PlayerSeason> offense;
    private final List<PlayerSeason> defense;
    private final int period;
    private final int secondsLeft;

    public Possession(Chance chance, List<PlayerSeason> offense, List<PlayerSeason> defense,
            int period, int secondsLeft) {
        if (offense.size() != PLAYERS_ON_COURT || defense.size() != PLAYERS_ON_COURT) {
            throw new IllegalArgumentException("Both teams need " + PLAYERS_ON_COURT + " players on court");
        }
        this.chance = chance;
        this.offense = offense;
        this.defense = defense;
        this.period = period;
        this.secondsLeft = secondsLeft;
    }

    /** Изиграва атаката и връща събитията в нея, подредени по време. */
    public List<GameEvent> play() {
        PlayerSeason player = pick(offense, Possession::attacksFinished);
        PlayerStats stats = player.stats();

        if (chance.happens(stats.turnovers(), attacksFinished(stats))) {
            return List.of(turnover(player));
        }
        if (chance.happens(foulsDrawn(stats), foulsDrawn(stats) + stats.fieldGoalAttempts())) {
            return freeThrows(player);
        }
        return shot(player);
    }

    private GameEvent turnover(PlayerSeason player) {
        boolean stolen = chance.happens(
                total(defense, PlayerStats::steals), total(offense, PlayerStats::turnovers));
        PlayerSeason stealer = stolen ? pick(defense, PlayerStats::steals) : null;
        return event(EventType.TURNOVER, player, stealer, 0, false);
    }

    private List<GameEvent> freeThrows(PlayerSeason player) {
        List<GameEvent> events = new ArrayList<>();
        boolean made = false;
        for (int i = 0; i < FREE_THROWS_PER_FOUL; i++) {
            made = chance.happens(player.stats().freeThrowPercentage(), 1);
            events.add(event(EventType.FREE_THROW, player, null, 1, made));
        }
        if (!made) {
            events.add(rebound());
        }
        return events;
    }

    private List<GameEvent> shot(PlayerSeason player) {
        PlayerStats stats = player.stats();
        boolean isThree = chance.happens(stats.threePointAttempts(), stats.fieldGoalAttempts());
        int value = isThree ? 3 : 2;
        double percentage = isThree ? stats.threePointPercentage() : stats.twoPointPercentage();

        if (chance.happens(percentage, 1)) {
            return List.of(event(EventType.SHOT, player, assistant(player), value, true));
        }
        return List.of(event(EventType.SHOT, player, null, value, false), rebound());
    }

    /** Връща null, когато кошът е без асистенция. */
    private PlayerSeason assistant(PlayerSeason shooter) {
        List<PlayerSeason> teammates = new ArrayList<>(offense);
        teammates.remove(shooter);

        boolean assisted = chance.happens(
                total(teammates, PlayerStats::assists), total(teammates, Possession::shotsMade));
        return assisted ? pick(teammates, PlayerStats::assists) : null;
    }

    private GameEvent rebound() {
        double offensive = total(offense, PlayerStats::offensiveRebounds);
        double defensive = total(defense, PlayerStats::defensiveRebounds);

        PlayerSeason player = chance.happens(offensive, offensive + defensive)
                ? pick(offense, PlayerStats::offensiveRebounds)
                : pick(defense, PlayerStats::defensiveRebounds);
        return event(EventType.REBOUND, player, null, 0, false);
    }

    private GameEvent event(EventType type, PlayerSeason player, PlayerSeason otherPlayer,
            int shotValue, boolean made) {
        return new GameEvent(period, secondsLeft, type, player, otherPlayer, shotValue, made);
    }

    /** Колко атаки на мач завършва играчът: със стрелба, с фал или със загубена топка. */
    private static double attacksFinished(PlayerStats stats) {
        return stats.fieldGoalAttempts() + foulsDrawn(stats) + stats.turnovers();
    }

    private static double foulsDrawn(PlayerStats stats) {
        return stats.freeThrowAttempts() / FREE_THROWS_PER_FOUL;
    }

    private static double shotsMade(PlayerStats stats) {
        double twoPointAttempts = stats.fieldGoalAttempts() - stats.threePointAttempts();
        return twoPointAttempts * stats.twoPointPercentage()
                + stats.threePointAttempts() * stats.threePointPercentage();
    }

    private PlayerSeason pick(List<PlayerSeason> players, ToDoubleFunction<PlayerStats> stat) {
        return chance.pick(players, player -> perMinute(player, stat));
    }

    private static double total(List<PlayerSeason> players, ToDoubleFunction<PlayerStats> stat) {
        double total = 0;
        for (PlayerSeason player : players) {
            total += perMinute(player, stat);
        }
        return total;
    }

    /** На минута, а не на мач, за да не губят резервите само защото играят по-малко. */
    private static double perMinute(PlayerSeason player, ToDoubleFunction<PlayerStats> stat) {
        double minutes = player.stats().minutes();
        return minutes == 0 ? 0 : stat.applyAsDouble(player.stats()) / minutes;
    }
}
