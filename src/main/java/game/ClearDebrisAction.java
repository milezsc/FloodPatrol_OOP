package game;

import model.InvalidMoveException;
import model.Inventory;
import model.MapTile;
import model.Obstacle;
import model.Rescuer;

/** Hit the debris on a neighbouring tile with clearing tools. */
public class ClearDebrisAction extends Action {
    private static final int MATERIAL_COST = 1;

    private final int x;
    private final int y;

    public ClearDebrisAction(int rescuerIndex, int x, int y) {
        super(rescuerIndex);
        this.x = x;
        this.y = y;
    }

    @Override
    TurnResult perform(GameController controller) throws InvalidMoveException {
        Rescuer rescuer = controller.rescuerAt(getRescuerIndex());
        MapTile target = controller.getMap().getTile(x, y);
        if (target == null) {
            return TurnResult.refused("That tile is outside the map.");
        }
        Inventory inventory = controller.getInventory();
        String toolName = Inventory.clearingToolsName();
        if (!inventory.hasEquipment(toolName)) {
            return TurnResult.refused("You have no clearing tools left.");
        }
        if (rescuer.getPosition().distanceTo(target) != 1) {
            return TurnResult.refused("Debris must be on a tile next to the rescuer.");
        }
        Obstacle obstacle = target.getObstacle();
        if (obstacle == null || obstacle.isResolved()) {
            return TurnResult.refused("There is nothing to clear there.");
        }
        boolean wasResolved = obstacle.isResolved();
        if (!rescuer.clearDebris(target)) {
            return TurnResult.refused("Clearing tools do not work on " + obstacle.getName().toLowerCase() + ".");
        }
        inventory.useEquipment(toolName);
        inventory.spendMaterials(MATERIAL_COST);
        if (controller.awardObjective(obstacle, wasResolved)) {
            return TurnResult.accepted("The road is clear! Objective done.");
        }
        return TurnResult.accepted("You hit the debris. " + obstacle.getHint());
    }
}
