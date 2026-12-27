package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A member of the rescue team. Moves along valid routes and escorts residents to the safe zone. */
public class Rescuer {
    private static final int MAX_ESCORT = 2;

    private final String name;
    private final List<Resident> escorted = new ArrayList<>();
    private MapTile position;
    private boolean onBoat;

    public Rescuer(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public MapTile getPosition() {
        return position;
    }

    /** True once a rescue boat has been launched for this rescuer. The boat stays with them for the level. */
    public boolean isOnBoat() {
        return onBoat;
    }

    public void boardBoat() {
        onBoat = true;
    }

    public void leaveBoat() {
        onBoat = false;
    }

    /** How many spaces this rescuer has. A child or adult takes 1 space, a senior citizen takes 2. */
    public int getMaxEscort() {
        return MAX_ESCORT;
    }

    public List<Resident> getEscorted() {
        return Collections.unmodifiableList(escorted);
    }

    public int getEscortSpaceUsed() {
        int used = 0;
        for (Resident resident : escorted) {
            used += resident.getEscortSpace();
        }
        return used;
    }

    public int getEscortSpaceLeft() {
        return MAX_ESCORT - getEscortSpaceUsed();
    }

    public boolean canEscortMore() {
        return getEscortSpaceLeft() > 0;
    }

    /** True if there is enough room for this particular person. */
    public boolean canEscort(Resident resident) {
        return resident.getEscortSpace() <= getEscortSpaceLeft();
    }

    /** Explains why this person cannot come along right now. */
    public String getNoRoomMessage(Resident resident) {
        int needed = resident.getEscortSpace();
        return resident.getName() + " needs " + needed + " free space" + (needed == 1 ? "" : "s") + ", but "
                + name + " has " + getEscortSpaceLeft() + ". Take your group to the safe zone first.";
    }

    /** Moves to a tile. Rules are checked by GridMap before this is called. Escorted residents follow. */
    public void moveTo(MapTile tile) {
        if (position != null) {
            position.setOccupied(false);
        }
        position = tile;
        tile.setOccupied(true);
        for (Resident resident : escorted) {
            resident.followTo(tile);
        }
    }

    /** Takes a resident along. Returns false if there is not enough room for that person. */
    public boolean escort(Resident resident) {
        if (!canEscort(resident) || resident.isRescued() || resident.isEscorted()) {
            return false;
        }
        resident.becomeEscortedBy(this);
        escorted.add(resident);
        return true;
    }

    /** Picks up a resident who waits on the current tile (not on a roof). Returns the resident or null. */
    public Resident tryPickUp() {
        Resident waiting = position.getResident();
        if (waiting != null && !waiting.isOnRoof() && escort(waiting)) {
            return waiting;
        }
        return null;
    }

    /** If the rescuer stands in the safe zone, every escorted resident is rescued. Returns the rescued residents. */
    public List<Resident> dropOffAtSafeZone() {
        List<Resident> saved = new ArrayList<>();
        if (position != null && position.isSafeZone()) {
            for (Resident resident : escorted) {
                resident.markRescued();
                saved.add(resident);
            }
            escorted.clear();
        }
        return saved;
    }

    /** Hits the obstacle on a neighbouring tile with clearing tools. Returns true if a hit landed. */
    public boolean clearDebris(MapTile tile) {
        if (position == null || position.distanceTo(tile) != 1) {
            return false;
        }
        Obstacle obstacle = tile.getObstacle();
        return obstacle != null && obstacle.clear();
    }

    @Override
    public String toString() {
        return name;
    }
}
