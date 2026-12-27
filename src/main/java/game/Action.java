package game;

import model.InvalidMoveException;

/**
 * One thing the player can do in a turn. Each subclass carries out its own action,
 * so the controller never needs a chain of type checks.
 */
public abstract class Action {
    private final int rescuerIndex;

    protected Action(int rescuerIndex) {
        this.rescuerIndex = rescuerIndex;
    }

    /** Which rescuer does this action (0 for R1, 1 for R2, and so on). */
    protected int getRescuerIndex() {
        return rescuerIndex;
    }

    /**
     * Carries out the action. Returns a refused result (no turn used) if the rules do not allow it.
     * Throws InvalidMoveException for an illegal move.
     */
    abstract TurnResult perform(GameController controller) throws InvalidMoveException;
}
