package model;

/** Reaches a resident on a roof, or secures a damaged bridge. */
public class RescueLadder extends RescueEquipment {
    private final int height;

    public RescueLadder() {
        super("Rescue Ladder", 2);
        this.height = 2;
    }

    public int getHeight() {
        return height;
    }

    @Override
    public boolean deploy(Rescuer rescuer, MapTile target) {
        if (!isNextTo(rescuer, target)) {
            return fail("Place the ladder on a tile next to the rescuer.");
        }
        Resident resident = target.getResident();
        if (resident != null && resident.isOnRoof()) {
            if (resident.getHeightAboveGround() > height) {
                return fail("The ladder is too short for that roof.");
            }
            if (!rescuer.escort(resident)) {
                return fail(rescuer.getNoRoomMessage(resident));
            }
            return true;
        }
        Obstacle obstacle = target.getObstacle();
        if (obstacle != null && obstacle.secure()) {
            return true;
        }
        return fail("A ladder only works on a roof with a resident or on a damaged bridge.");
    }

    @Override
    public String getFailMessage() {
        return getFailReasonOr("The ladder cannot be used there.");
    }

    @Override
    public String getDescription() {
        return "Reach a resident on a roof, or secure a damaged bridge. Use it on a tile next to the rescuer.";
    }

    @Override
    public String getSuccessMessage() {
        return "The ladder is in place.";
    }
}
