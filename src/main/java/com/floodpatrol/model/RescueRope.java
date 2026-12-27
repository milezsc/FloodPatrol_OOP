package com.floodpatrol.model;

import com.floodpatrol.game.ActionResult;

public class RescueRope extends RescueEquipment {
    public RescueRope() {
        super(
                "ROPE",
                "Rescue Rope",
                "Secures a damaged bridge so rescuers and residents can cross on foot.",
                20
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
            return ActionResult.failure("Select an adjacent damaged bridge tile.");
        }

        MapTile targetTile = map.getTile(target);
        if (!(targetTile.getObstacle() instanceof DamagedBridge bridge)) {
            return ActionResult.failure("Rescue Rope can only be deployed on a Damaged Bridge.");
        }
        if (bridge.isResolved()) {
            return ActionResult.failure("This bridge already has a safety line secured.");
        }

        bridge.secureWithRope();
        if (map.claimBonusObjective(target)) {
            scoreManager.recordObjectiveCompleted();
        }

        return ActionResult.success(
                rescuer.getId() + " secured a Rescue Rope across the damaged bridge."
        );
    }
}
