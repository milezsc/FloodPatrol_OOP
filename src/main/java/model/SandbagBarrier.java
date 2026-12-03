package model;

/** Holds back the water on one dry tile for a few turns. */
public class SandbagBarrier extends RescueEquipment {
    private final int turnsProtected;

    public SandbagBarrier() {
        super("Sandbags", 1);
        this.turnsProtected = 3;
    }

    public int getTurnsProtected() {
        return turnsProtected;
    }

    @Override
    public boolean deploy(Rescuer rescuer, MapTile target) {
        if (rescuer.getPosition() == null || target == null || rescuer.getPosition().distanceTo(target) > 1) {
            return fail("Place sandbags on the rescuer's tile or on a tile next to it.");
        }
        if (target.getTerrain() != TileState.SAFE || target.isSafeZone()) {
            return fail("Sandbags only protect dry ground outside the safe zone.");
        }
        if (target.isProtected()) {
            return fail("That tile is already protected.");
        }
        target.protect(turnsProtected);
        return true;
    }

    @Override
    public String getFailMessage() {
        return getFailReasonOr("Sandbags cannot be placed there.");
    }

    @Override
    public String getDescription() {
        return "Keep one dry tile free of water for " + turnsProtected + " turns. Use it on your tile or a tile next to you.";
    }

    @Override
    public String getSuccessMessage() {
        return "Sandbags placed. The tile stays dry for " + turnsProtected + " turns.";
    }
}
