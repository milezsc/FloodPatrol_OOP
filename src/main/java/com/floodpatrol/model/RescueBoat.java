package com.floodpatrol.model;

import com.floodpatrol.game.ActionResult;

public class RescueBoat extends RescueEquipment {
    public RescueBoat() {
        super(
                "BOAT",
                "Rescue Boat",
                "Launches an inflatable rescue boat onto flooded streets or deep water (carries R1 + 2 rooftop victims).",
                45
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
        if (rescuer.isInBoat()) {
            return ActionResult.failure(rescuer.getId() + " is already piloting a Rescue Boat.");
        }
        if (!map.isInBounds(target) || !isWithinRange(rescuer.getPosition(), target, 1)) {
            return ActionResult.failure("Select your flooded tile or an adjacent flooded street/river tile to launch.");
        }

        MapTile targetTile = map.getTile(target);
        if (target.equals(rescuer.getPosition())) {
            boolean canLaunchHere = !targetTile.hasParkedBoat()
                    && (targetTile.getObstacle() == null || targetTile.getObstacle().isPassableByBoat())
                    && (targetTile.getTerrain().isBaseNavigableByBoat()
                    || (targetTile.getTerrain().isBaseWalkable()
                    && targetTile.getTerrain() != TerrainType.EVACUATION_CENTER
                    && targetTile.isFlooded()));
            if (!canLaunchHere) {
                return ActionResult.failure("Step onto a flooded street tile first to launch a boat.");
            }
            rescuer.setInBoat(true);
            for (Resident r : targetTile.getResidents()) {
                if (r.isAwaitingRescue() && !r.isOnRooftop() && rescuer.canEscortMore()) {
                    rescuer.addEscortedResident(r);
                }
            }
            return ActionResult.success(
                    rescuer.getId() + " launched the Rescue Boat at " + target + " (Capacity: 2 victims)."
            );
        }

        if (!targetTile.canEnterByBoat()) {
            return ActionResult.failure("Cannot launch a boat onto that tile.");
        }

        rescuer.setInBoat(true);
        map.moveRescuerTo(rescuer, target);

        for (Resident r : targetTile.getResidents()) {
            if (r.isAwaitingRescue() && !r.isOnRooftop() && rescuer.canEscortMore()) {
                rescuer.addEscortedResident(r);
            }
        }

        return ActionResult.success(
                rescuer.getId() + " launched the Rescue Boat into the floodwater (Capacity: 2 victims)."
        );
    }
}
