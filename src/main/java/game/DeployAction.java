package game;

import model.InvalidMoveException;
import model.Inventory;
import model.MapTile;
import model.Obstacle;
import model.RescueEquipment;
import model.Rescuer;

/** Use one piece of rescue equipment on a tile. The tool decides what happens, whatever its type. */
public class DeployAction extends Action {
    private final String toolName;
    private final int x;
    private final int y;

    public DeployAction(int rescuerIndex, String toolName, int x, int y) {
        super(rescuerIndex);
        this.toolName = toolName;
        this.x = x;
        this.y = y;
    }

    @Override
    TurnResult perform(GameController controller) throws InvalidMoveException {
        Rescuer rescuer = controller.rescuerAt(getRescuerIndex());
        RescueEquipment tool = controller.findEquipment(toolName);
        if (tool == null) {
            return TurnResult.refused("Unknown tool: " + toolName + ".");
        }
        Inventory inventory = controller.getInventory();
        if (!inventory.hasEquipment(tool.getName())) {
            return TurnResult.refused("You have no " + tool.getName() + " left.");
        }
        MapTile target = controller.getMap().getTile(x, y);
        if (target == null) {
            return TurnResult.refused("That tile is outside the map.");
        }
        Obstacle obstacle = target.getObstacle();
        boolean wasResolved = obstacle != null && obstacle.isResolved();

        if (!tool.deploy(rescuer, target)) {
            return TurnResult.refused(tool.getFailMessage());
        }
        inventory.useEquipment(tool.getName());
        inventory.spendMaterials(tool.getMaterialCost());

        StringBuilder text = new StringBuilder(tool.getSuccessMessage());
        if (controller.awardObjective(obstacle, wasResolved)) {
            text.append(" Objective done!");
        }
        text.append(' ').append(controller.resolveArrival(rescuer));
        return TurnResult.accepted(text.toString().trim());
    }
}
