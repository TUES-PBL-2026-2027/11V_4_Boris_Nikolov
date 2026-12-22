package engine;

import model.Game;
import model.Team;

/** Изиграва цял мач, атака по атака. */
public class GameSimulator {

    private final RotationStrategy rotation;

    public GameSimulator(RotationStrategy rotation) {
        this.rotation = rotation;
    }

    /** С еднакви отбори и еднакъв seed мачът винаги излиза същият. */
    public Game simulate(Team home, Team away, long seed) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
