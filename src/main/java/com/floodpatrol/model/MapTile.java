package com.floodpatrol.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MapTile {
    private final Position position;
    private TerrainType terrain;
    private boolean flooded;
    private boolean surgeFlooded;
    private boolean floodWarning;
    private boolean hasParkedBoat;
    private Obstacle obstacle;
    private Rescuer rescuer;
    private final List<Resident> residents;
    private int houseVariant;

    public MapTile(Position position, TerrainType terrain) {
        this.position = position;
        this.terrain = terrain;
        this.flooded = (terrain != TerrainType.EVACUATION_CENTER);
        this.surgeFlooded = false;
        this.floodWarning = false;
        this.hasParkedBoat = false;
        this.residents = new ArrayList<>();
        this.houseVariant = 0;
    }

    public Position getPosition() {
        return position;
    }

    public TerrainType getTerrain() {
        return terrain;
    }

    public void setTerrain(TerrainType terrain) {
        this.terrain = terrain;
        if (terrain == TerrainType.EVACUATION_CENTER) {
            this.flooded = false;
            this.surgeFlooded = false;
        }
    }

    public int getHouseVariant() {
        return houseVariant;
    }

    public void setHouseVariant(int houseVariant) {
        this.houseVariant = houseVariant;
    }

    public boolean isFlooded() {
        return flooded;
    }

    public void setFlooded(boolean flooded) {
        this.flooded = flooded;
        if (flooded) {
            this.floodWarning = false;
        } else {
            this.surgeFlooded = false;
        }
    }

    public boolean isSurgeFlooded() {
        return surgeFlooded;
    }

    public void setSurgeFlooded(boolean surgeFlooded) {
        this.surgeFlooded = surgeFlooded;
        if (surgeFlooded) {
            this.flooded = true;
            this.floodWarning = false;
        }
    }

    public boolean isFloodWarning() {
        return floodWarning;
    }

    public void setFloodWarning(boolean floodWarning) {
        this.floodWarning = floodWarning;
    }

    public boolean hasParkedBoat() {
        return hasParkedBoat;
    }

    public void setHasParkedBoat(boolean hasParkedBoat) {
        this.hasParkedBoat = hasParkedBoat;
    }

    public Obstacle getObstacle() {
        return obstacle;
    }

    public void setObstacle(Obstacle obstacle) {
        this.obstacle = obstacle;
    }

    public Rescuer getRescuer() {
        return rescuer;
    }

    public void setRescuer(Rescuer rescuer) {
        this.rescuer = rescuer;
    }

    public List<Resident> getResidents() {
        return Collections.unmodifiableList(residents);
    }

    public void addResident(Resident resident) {
        if (!residents.contains(resident)) {
            residents.add(resident);
        }
    }

    public void removeResident(Resident resident) {
        residents.remove(resident);
    }

    public boolean canEnterOnFoot() {
        if (rescuer != null) {
            return false;
        }
        if (obstacle != null && !obstacle.isPassableOnFoot()) {
            return false;
        }
        return terrain.isBaseWalkable();
    }

    public boolean canEnterByBoat() {
        if (rescuer != null || hasParkedBoat) {
            return false;
        }
        if (obstacle != null) {
            return obstacle.isPassableByBoat();
        }
        if (terrain.isBaseNavigableByBoat()) {
            return true;
        }
        return terrain.isBaseWalkable() && terrain != TerrainType.EVACUATION_CENTER && flooded;
    }

    public String getMovementBlockReason(boolean inBoat) {
        if (rescuer != null) {
            return "Another rescuer is already occupying that tile.";
        }
        if (inBoat && hasParkedBoat) {
            return "Another rescue boat is moored at that tile.";
        }
        if (obstacle != null) {
            if (inBoat && !obstacle.isPassableByBoat()) {
                return obstacle.getBlockedMessage(true);
            }
            if (!inBoat && !obstacle.isPassableOnFoot()) {
                return obstacle.getBlockedMessage(false);
            }
        }
        if (terrain == TerrainType.GRASS) {
            return "Flooded lawns and fenced yards block movement. Stay on the flooded streets!";
        }
        if (terrain.isBuilding()) {
            return "Use the Rescue Ladder to extract stranded residents from this roof.";
        }
        return "That tile is not accessible.";
    }
}
