package com.floodpatrol.model;

import com.floodpatrol.game.ActionResult;

public class ClearingTool extends RescueEquipment {
    public ClearingTool() {
        super(
                "CLEARING_TOOL",
                "Clearing Tools",
                "Removes fallen trees and road debris blocking the street.",
                15
        );
    }

    @Override
    public ActionResult deploy(
            GridMap map,
            Rescuer rescuer,
            Position target,
            FloodSystem floodSystem,
            ScoreManager scoreManager
    ) {
        if (!map.isInBounds(target) || rescuer.getPosition().manhattanDistance(target) != 1) {
            return ActionResult.failure("Select an adjacent street tile containing road debris.");
        }

        MapTile targetTile = map.getTile(target);
        if (!(targetTile.getObstacle() instanceof Debris debris)) {
            return ActionResult.failure("There is no debris to clear on that tile.");
        }
        if (debris.isResolved()) {
            return ActionResult.failure("That debris has already been cleared.");
        }

        debris.clear();
        targetTile.setObstacle(null);
        if (map.claimBonusObjective(target)) {
            scoreManager.recordObjectiveCompleted();
        }

        return ActionResult.success(
                rescuer.getId() + " cleared the " + debris.getDebrisType() + " from the street."
        );
    }
}
