package model;

/** Launches into floodwater. After that the rescuer can cross water for the rest of the level. */
public class RescueBoat extends RescueEquipment {
    private final int capacity;

    public RescueBoat() {
        super("Rescue Boat", 3);
        this.capacity = 2;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public boolean deploy(Rescuer rescuer, MapTile target) {
        if (rescuer.isOnBoat()) {
            return fail("This rescuer already has a boat.");
        }
        if (!isNextTo(rescuer, target)) {
            return fail("Launch the boat into a flooded tile next to the rescuer.");
        }
        if (target.getTerrain() != TileState.FLOODED) {
            return fail("A boat can only be launched into floodwater.");
        }
        if (target.getState() == TileState.OCCUPIED) {
            return fail("Another rescuer is already there.");
        }
        if (rescuer.getEscortSpaceUsed() > capacity) {
            return fail("The boat has only " + capacity + " spaces.");
        }
        rescuer.boardBoat();
        if (!target.allowsEntry(rescuer)) {
            rescuer.leaveBoat();
            return fail(target.getEntryProblem(rescuer));
        }
        rescuer.moveTo(target);
        return true;
    }

    @Override
    public String getFailMessage() {
        return getFailReasonOr("A boat can only move on flooded tiles.");
    }

    @Override
    public String getDescription() {
        return "Launch into floodwater next to you. The boat then crosses water for the whole level.";
    }

    @Override
    public String getSuccessMessage() {
        return "The boat is launched. This rescuer can now cross floodwater.";
    }
}
