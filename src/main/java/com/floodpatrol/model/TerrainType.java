package com.floodpatrol.model;

public enum TerrainType {
    ROAD(true, false),
    SIDEWALK(true, false),
    GRASS(false, false),
    RIVER_BANK(true, false),
    HOUSE_FOUNDATION(false, false),
    HOUSE_ROOF(false, false),
    EVACUATION_CENTER(true, false),
    WATER_CHANNEL(false, true);

    private final boolean baseWalkable;
    private final boolean baseNavigableByBoat;

    TerrainType(boolean baseWalkable, boolean baseNavigableByBoat) {
        this.baseWalkable = baseWalkable;
        this.baseNavigableByBoat = baseNavigableByBoat;
    }

    public boolean isBaseWalkable() {
        return baseWalkable;
    }

    public boolean isBaseNavigableByBoat() {
        return baseNavigableByBoat;
    }

    public boolean isBuilding() {
        return this == HOUSE_FOUNDATION || this == HOUSE_ROOF;
    }
}
