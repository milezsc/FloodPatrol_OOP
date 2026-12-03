package model;

/**
 * One position on the grid.
 * The terrain is the real condition of the ground (SAFE, FLOODED or BLOCKED).
 * getState() reports OCCUPIED while a rescuer stands here, and terrain comes back when the rescuer leaves.
 * A tile floods when the water level climbs above its elevation, unless sandbags protect it.
 */
public class MapTile {
    private final int x;
    private final int y;
    private final int elevation;
    private TileState terrain;
    private boolean occupied;
    private boolean safeZone;
    private int protectedTurns;
    private Obstacle obstacle;
    private Resident resident;

    public MapTile(int x, int y, TileState terrain, int elevation) {
        this.x = x;
        this.y = y;
        this.terrain = terrain;
        this.elevation = elevation;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getElevation() {
        return elevation;
    }

    /** The visible state: OCCUPIED wins while a rescuer stands on the tile. */
    public TileState getState() {
        return occupied ? TileState.OCCUPIED : terrain;
    }

    /** The condition of the ground itself, ignoring who stands on it. */
    public TileState getTerrain() {
        return terrain;
    }

    public void setState(TileState state) {
        if (state == TileState.OCCUPIED) {
            occupied = true;
        } else {
            terrain = state;
        }
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public boolean isSafeZone() {
        return safeZone;
    }

    public void setSafeZone(boolean safeZone) {
        this.safeZone = safeZone;
    }

    public boolean isProtected() {
        return protectedTurns > 0;
    }

    public int getProtectedTurns() {
        return protectedTurns;
    }

    public void protect(int turns) {
        this.protectedTurns = Math.max(0, turns);
    }

    public void tickProtection() {
        if (protectedTurns > 0) {
            protectedTurns--;
        }
    }

    public Obstacle getObstacle() {
        return obstacle;
    }

    public void setObstacle(Obstacle obstacle) {
        this.obstacle = obstacle;
    }

    public Resident getResident() {
        return resident;
    }

    public void setResident(Resident resident) {
        this.resident = resident;
    }

    /** True if the tile cannot be walked on at all (a wall or an unresolved obstacle). */
    public boolean isBlocked() {
        return terrain == TileState.BLOCKED || (obstacle != null && !obstacle.isResolved());
    }

    /** Manhattan distance to another tile. */
    public int distanceTo(MapTile other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }

    /** Polymorphic check: the obstacle and the terrain each get a vote. */
    public boolean allowsEntry(Rescuer rescuer) {
        if (obstacle != null && !obstacle.canPass(rescuer)) {
            return false;
        }
        return terrain.allowsEntry(rescuer.isOnBoat());
    }

    /** A message that explains why this rescuer cannot enter. */
    public String getEntryProblem(Rescuer rescuer) {
        if (obstacle != null && !obstacle.canPass(rescuer)) {
            return obstacle.getHint();
        }
        if (terrain == TileState.FLOODED) {
            return "Floodwater is too strong to walk through. A rescue boat is needed.";
        }
        if (terrain == TileState.BLOCKED) {
            return "That tile is blocked.";
        }
        return "You cannot enter that tile.";
    }

    /**
     * Called by the flood system. Floods the tile if the water is higher than its elevation
     * and no sandbags protect it. Returns true if the tile flooded just now.
     */
    public boolean updateFlood(int waterLevel) {
        if (terrain != TileState.SAFE || safeZone || elevation >= waterLevel || isProtected()) {
            return false;
        }
        terrain = TileState.FLOODED;
        return true;
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ") " + getState();
    }
}
