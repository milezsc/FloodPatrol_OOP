package model;

/** Pulls a resident across a short gap, or secures a damaged bridge. */
public class RescueRope extends RescueEquipment {
    private final int length;

    public RescueRope() {
        super("Rescue Rope", 1);
        this.length = 2;
    }

    public int getLength() {
        return length;
    }

    @Override
    public boolean deploy(Rescuer rescuer, MapTile target) {
        MapTile from = rescuer.getPosition();
        if (from == null || target == null) {
            return fail("There is nothing to throw the rope to.");
        }
        int distance = from.distanceTo(target);
        boolean straightLine = from.getX() == target.getX() || from.getY() == target.getY();
        if (distance < 1 || distance > length || !straightLine) {
            return fail("The rope reaches up to " + length + " tiles in a straight line.");
        }
        Resident resident = target.getResident();
        if (resident != null && !resident.isOnRoof()) {
            if (!rescuer.escort(resident)) {
                return fail(rescuer.getNoRoomMessage(resident));
            }
            return true;
        }
        Obstacle obstacle = target.getObstacle();
        if (distance == 1 && obstacle != null && obstacle.secure()) {
            return true;
        }
        return fail("A rope can pull a resident across a gap or secure a damaged bridge next to you.");
    }

    @Override
    public String getFailMessage() {
        return getFailReasonOr("The rope cannot be used there.");
    }

    @Override
    public String getDescription() {
        return "Pull a resident across a gap (2 tiles in a line), or secure a damaged bridge next to you.";
    }

    @Override
    public String getSuccessMessage() {
        return "The rope holds.";
    }
}
