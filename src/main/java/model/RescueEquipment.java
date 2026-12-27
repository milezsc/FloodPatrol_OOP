package model;

/**
 * Base class for every rescue tool. It holds shared data only.
 * Each subclass supplies its own deploy() effect and its own failure message.
 * The game keeps a list of RescueEquipment and calls deploy() without checking the type.
 */
public abstract class RescueEquipment {
    private final String name;
    private final int materialCost;
    private String failReason = "";

    protected RescueEquipment(String name, int materialCost) {
        this.name = name;
        this.materialCost = materialCost;
    }

    /** Uses the tool. Returns true if it worked. On false, getFailMessage() explains why. */
    public abstract boolean deploy(Rescuer rescuer, MapTile target);

    /** The reason the last deploy() failed, in words the player can read. */
    public abstract String getFailMessage();

    /** A one line help text for menus and tooltips. */
    public abstract String getDescription();

    /** What the player sees after the tool worked. */
    public String getSuccessMessage() {
        return name + " used.";
    }

    public String getName() {
        return name;
    }

    public int getMaterialCost() {
        return materialCost;
    }

    /** Subclasses call this to record why deploy() failed. Always returns false. */
    protected boolean fail(String reason) {
        this.failReason = reason;
        return false;
    }

    protected String getFailReasonOr(String fallback) {
        return failReason.isEmpty() ? fallback : failReason;
    }

    /** True if the target tile touches the rescuer's tile (up, down, left or right). */
    protected boolean isNextTo(Rescuer rescuer, MapTile target) {
        return rescuer.getPosition() != null && target != null && rescuer.getPosition().distanceTo(target) == 1;
    }

    @Override
    public String toString() {
        return name;
    }
}
