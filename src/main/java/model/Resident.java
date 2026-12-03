package model;

/**
 * A person who needs help. Residents wait on a tile or on a roof until a rescuer takes them to the safe zone.
 * The kind of person (child, adult, senior citizen) decides how much room they need with a rescuer,
 * how many points they are worth, and what they call out. Each subclass answers those questions itself.
 */
public abstract class Resident {
    private static final int ROOF_HEIGHT = 2;

    private final String name;
    private MapTile position;
    private boolean onRoof;
    private boolean rescued;
    private boolean touchedByWater;
    private Rescuer escortedBy;

    protected Resident(String name, boolean onRoof) {
        this.name = name;
        this.onRoof = onRoof;
    }

    /** Short kind of person, for example "Child". */
    public abstract String getTypeName();

    /** How many of a rescuer's spaces this person needs while walking to the safe zone. */
    public abstract int getEscortSpace();

    /** Points for rescuing this person (the controller multiplies this by the level number). */
    public abstract int getRescuePoints();

    /** What the person calls out while they wait. */
    public abstract String getCallForHelp();

    public String getName() {
        return name;
    }

    /** The name and the kind of person, for example "Mika (child)". */
    public String getDisplayName() {
        return name + " (" + getTypeName().toLowerCase() + ")";
    }

    public MapTile getPosition() {
        return position;
    }

    void setPosition(MapTile position) {
        this.position = position;
    }

    public boolean isOnRoof() {
        return onRoof;
    }

    /** How high above the ground this resident waits. A ladder must be at least this tall. */
    public int getHeightAboveGround() {
        return onRoof ? ROOF_HEIGHT : 0;
    }

    public boolean isRescued() {
        return rescued;
    }

    public boolean isEscorted() {
        return escortedBy != null;
    }

    public Rescuer getEscort() {
        return escortedBy;
    }

    public boolean hasBeenTouchedByWater() {
        return touchedByWater;
    }

    /** The resident leaves the waiting tile and walks with the rescuer. */
    void becomeEscortedBy(Rescuer rescuer) {
        if (position != null && position.getResident() == this) {
            position.setResident(null);
        }
        this.escortedBy = rescuer;
        this.onRoof = false;
        this.position = rescuer.getPosition();
    }

    /** An escorted resident always stands on the same tile as the rescuer. */
    void followTo(MapTile tile) {
        this.position = tile;
    }

    void markRescued() {
        this.rescued = true;
        this.escortedBy = null;
    }

    /**
     * Checks if floodwater reaches this resident. Returns true only the first time,
     * so the extra danger is added once for each resident.
     */
    public boolean checkTouchedByWater(int waterLevel) {
        if (rescued || touchedByWater || !isExposedToWater(waterLevel)) {
            return false;
        }
        touchedByWater = true;
        return true;
    }

    private boolean isExposedToWater(int waterLevel) {
        if (position == null) {
            return false;
        }
        if (escortedBy != null && escortedBy.isOnBoat()) {
            return false;
        }
        if (onRoof) {
            return waterLevel > position.getElevation() + ROOF_HEIGHT;
        }
        return position.getTerrain() == TileState.FLOODED;
    }

    @Override
    public String toString() {
        return name;
    }
}
