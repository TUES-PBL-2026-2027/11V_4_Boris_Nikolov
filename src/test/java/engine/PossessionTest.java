package engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import model.EventType;
import model.GameEvent;
import model.PlayerSeason;
import model.PlayerStats;
import model.TestPlayers;
import org.junit.jupiter.api.Test;

/** Играчите тук умеят само едно нещо, за да е ясно предварително как свършва атаката. */
class PossessionTest {

    private static final long SEED = 42;
    private static final int TRIES = 10_000;
    private static final double TOLERANCE = 0.02;

    private final Chance chance = new Chance(SEED);

    private final PlayerStats nothing = new StatsBuilder().build();
    private final PlayerStats losesBall = new StatsBuilder().turnovers(3).build();
    private final PlayerStats stealsBall = new StatsBuilder().steals(3).build();
    private final PlayerStats scoresTwos = new StatsBuilder().twos(10, 1).build();
    private final PlayerStats missesTwos = new StatsBuilder().twos(10, 0).build();
    private final PlayerStats rebounds = new StatsBuilder().rebounds(5, 5).build();

    @Test
    void turnoverWithoutStealHasNoOtherPlayer() {
        List<GameEvent> events = play(five(1, losesBall), five(11, nothing));

        assertEquals(1, events.size());
        assertEquals(EventType.TURNOVER, events.get(0).type());
        assertNull(events.get(0).otherPlayer());
    }

    @Test
    void stealIsMadeByDefender() {
        List<PlayerSeason> defense = five(11, stealsBall);

        List<GameEvent> events = play(five(1, losesBall), defense);

        assertEquals(EventType.TURNOVER, events.get(0).type());
        assertTrue(defense.contains(events.get(0).otherPlayer()));
    }

    @Test
    void madeTwoEndsThePossession() {
        List<GameEvent> events = play(five(1, scoresTwos), five(11, rebounds));

        assertEquals(1, events.size());
        assertEquals(EventType.SHOT, events.get(0).type());
        assertEquals(2, events.get(0).shotValue());
        assertTrue(events.get(0).made());
    }

    @Test
    void playerWhoOnlyShootsThreesTakesThree() {
        PlayerStats scoresThrees = new StatsBuilder().threes(10, 1).build();

        List<GameEvent> events = play(five(1, scoresThrees), five(11, rebounds));

        assertEquals(3, events.get(0).shotValue());
        assertTrue(events.get(0).made());
    }

    @Test
    void missedShotIsReboundedByDefense() {
        List<PlayerSeason> defense = five(11, rebounds);

        List<GameEvent> events = play(five(1, missesTwos), defense);

        assertEquals(2, events.size());
        assertFalse(events.get(0).made());
        assertEquals(EventType.REBOUND, events.get(1).type());
        assertTrue(defense.contains(events.get(1).player()));
    }

    @Test
    void missedShotIsReboundedByOffenseWhenDefenseNeverRebounds() {
        PlayerStats missesAndRebounds = new StatsBuilder().twos(10, 0).rebounds(5, 5).build();
        List<PlayerSeason> offense = five(1, missesAndRebounds);

        List<GameEvent> events = play(offense, five(11, nothing));

        assertEquals(EventType.REBOUND, events.get(1).type());
        assertTrue(offense.contains(events.get(1).player()));
    }

    @Test
    void foulGivesTwoFreeThrowsToTheSamePlayer() {
        PlayerStats scoresFreeThrows = new StatsBuilder().freeThrows(6, 1).build();

        List<GameEvent> events = play(five(1, scoresFreeThrows), five(11, rebounds));

        assertEquals(2, events.size());
        for (GameEvent event : events) {
            assertEquals(EventType.FREE_THROW, event.type());
            assertTrue(event.made());
        }
        assertEquals(events.get(0).player(), events.get(1).player());
    }

    @Test
    void onlyTheLastMissedFreeThrowIsRebounded() {
        PlayerStats missesFreeThrows = new StatsBuilder().freeThrows(6, 0).build();

        List<GameEvent> events = play(five(1, missesFreeThrows), five(11, rebounds));

        assertEquals(3, events.size());
        assertEquals(EventType.FREE_THROW, events.get(0).type());
        assertEquals(EventType.FREE_THROW, events.get(1).type());
        assertEquals(EventType.REBOUND, events.get(2).type());
    }

    @Test
    void assistComesFromTeammate() {
        PlayerStats scoresAndPasses = new StatsBuilder().twos(10, 1).assists(10).build();
        List<PlayerSeason> offense = five(1, scoresAndPasses);

        for (int i = 0; i < TRIES; i++) {
            GameEvent shot = play(offense, five(11, nothing)).get(0);
            assertTrue(offense.contains(shot.otherPlayer()));
            assertNotEquals(shot.player(), shot.otherPlayer());
        }
    }

    @Test
    void missedShotHasNoAssist() {
        PlayerStats missesAndPasses = new StatsBuilder().twos(10, 0).assists(10).build();

        assertNull(play(five(1, missesAndPasses), five(11, rebounds)).get(0).otherPlayer());
    }

    /** Резервата играе 3 пъти по-малко, но докато е на терена, стреля също толкова често. */
    @Test
    void shotsDependOnMinutesPlayed() {
        PlayerStats starter = new StatsBuilder().minutes(36).twos(15, 1).build();
        PlayerStats reserve = new StatsBuilder().minutes(12).twos(5, 1).build();
        List<PlayerSeason> offense = five(1, starter);
        PlayerSeason reservePlayer = TestPlayers.player(6, 6, reserve);
        offense.set(4, reservePlayer);

        int reserveShots = 0;
        for (int i = 0; i < TRIES; i++) {
            if (play(offense, five(11, nothing)).get(0).player().equals(reservePlayer)) {
                reserveShots++;
            }
        }

        assertEquals(0.2, (double) reserveShots / TRIES, TOLERANCE);
    }

    @Test
    void worksWhenNobodyHasAnyStats() {
        PlayerStats empty = new StatsBuilder().minutes(0).build();

        List<GameEvent> events = play(five(1, empty), five(11, empty));

        assertEquals(EventType.SHOT, events.get(0).type());
        assertEquals(EventType.REBOUND, events.get(1).type());
    }

    @Test
    void eventsKeepThePeriodAndTime() {
        for (GameEvent event : play(five(1, missesTwos), five(11, rebounds))) {
            assertEquals(4, event.period());
            assertEquals(100, event.secondsLeft());
        }
    }

    @Test
    void rejectsLineupThatIsNotFivePlayers() {
        List<PlayerSeason> five = TestPlayers.players(5, 1);
        List<PlayerSeason> four = TestPlayers.players(4, 11);
        List<PlayerSeason> six = TestPlayers.players(6, 11);

        assertThrows(IllegalArgumentException.class, () -> play(four, five));
        assertThrows(IllegalArgumentException.class, () -> play(five, six));
    }

    private List<GameEvent> play(List<PlayerSeason> offense, List<PlayerSeason> defense) {
        return new Possession(chance, offense, defense, 4, 100).play();
    }

    private List<PlayerSeason> five(int firstId, PlayerStats stats) {
        List<PlayerSeason> players = new ArrayList<>();
        for (int id = firstId; id < firstId + 5; id++) {
            players.add(TestPlayers.player(id, id, stats));
        }
        return players;
    }

    /** Започва от нули и променя само статистиката, важна за теста. */
    private static class StatsBuilder {

        private double minutes = 30;
        private double twoAttempts;
        private double twoPercentage;
        private double threeAttempts;
        private double threePercentage;
        private double freeThrowAttempts;
        private double freeThrowPercentage;
        private double offensiveRebounds;
        private double defensiveRebounds;
        private double assists;
        private double steals;
        private double turnovers;

        StatsBuilder minutes(double value) {
            minutes = value;
            return this;
        }

        StatsBuilder twos(double attempts, double percentage) {
            twoAttempts = attempts;
            twoPercentage = percentage;
            return this;
        }

        StatsBuilder threes(double attempts, double percentage) {
            threeAttempts = attempts;
            threePercentage = percentage;
            return this;
        }

        StatsBuilder freeThrows(double attempts, double percentage) {
            freeThrowAttempts = attempts;
            freeThrowPercentage = percentage;
            return this;
        }

        StatsBuilder rebounds(double offensive, double defensive) {
            offensiveRebounds = offensive;
            defensiveRebounds = defensive;
            return this;
        }

        StatsBuilder assists(double value) {
            assists = value;
            return this;
        }

        StatsBuilder steals(double value) {
            steals = value;
            return this;
        }

        StatsBuilder turnovers(double value) {
            turnovers = value;
            return this;
        }

        PlayerStats build() {
            return new PlayerStats(82, minutes, twoAttempts + threeAttempts, threeAttempts,
                    freeThrowAttempts, twoPercentage, threePercentage, freeThrowPercentage,
                    offensiveRebounds, defensiveRebounds, assists, steals, 0, turnovers, 0);
        }
    }
}
