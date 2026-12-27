package com.floodpatrol.model;

import com.floodpatrol.game.ActionResult;

public class RescueLadder extends RescueEquipment {
    public RescueLadder() {
        super(
                "LADDER",
                "Rescue Ladder",
                "Permanent reusable ladder that brings stranded victims down from adjacent rooftops.",
                25,
                true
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
            return ActionResult.failure("Pull alongside an adjacent house roof to extract a victim.");
        }
        if (!rescuer.canEscortMore()) {
            return ActionResult.failure(
                    rescuer.getId() + " is at full capacity (" + rescuer.getEscortedCount() + "/" + rescuer.getMaxCapacity()
                            + "). Return to EVAC SAFE first!"
            );
        }

        MapTile targetTile = map.getTile(target);
        Resident rooftopResident = null;
        for (Resident r : targetTile.getResidents()) {
            if (r.isAwaitingRescue() && r.isOnRooftop()) {
                rooftopResident = r;
                break;
            }
        }

        if (rooftopResident == null) {
            return ActionResult.failure("No stranded rooftop resident at the selected tile.");
        }

        targetTile.removeResident(rooftopResident);
        rooftopResident.bringDownFromRooftop(rescuer.getPosition());
        rescuer.addEscortedResident(rooftopResident);
        map.getTile(rescuer.getPosition()).addResident(rooftopResident);

        if (map.claimBonusObjective(target)) {
            scoreManager.recordObjectiveCompleted();
        }

        String vesselNote = rescuer.isInBoat()
                ? " aboard the Rescue Boat (" + rescuer.getEscortedCount() + "/2 seats filled)."
                : " on foot (" + rescuer.getEscortedCount() + "/1 capacity).";

        return ActionResult.success(
                rescuer.getId() + " extended the Rescue Ladder and brought " + rooftopResident.getName() + " down from the roof" + vesselNote
        );
    }
}
