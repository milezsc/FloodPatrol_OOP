package game;

import model.InvalidMoveException;
import model.Rescuer;

/** Move one rescuer to a neighbouring tile. */
public class MoveAction extends Action {
    private final int x;
    private final int y;

    public MoveAction(int rescuerIndex, int x, int y) {
        super(rescuerIndex);
        this.x = x;
        this.y = y;
    }

    @Override
    TurnResult perform(GameController controller) throws InvalidMoveException {
        Rescuer rescuer = controller.rescuerAt(getRescuerIndex());
        controller.getMap().moveRescuer(rescuer, x, y);
        String arrival = controller.resolveArrival(rescuer);
        return TurnResult.accepted((rescuer.getName() + " moved to (" + x + ", " + y + "). " + arrival).trim());
    }
}
