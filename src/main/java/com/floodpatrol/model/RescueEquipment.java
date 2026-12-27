package com.floodpatrol.model;

import com.floodpatrol.game.ActionResult;

public abstract class RescueEquipment {
    private final String id;
    private final String displayName;
    private final String description;
    private final int materialCost;
    private final boolean permanent;

    protected RescueEquipment(String id, String displayName, String description, int materialCost) {
        this(id, displayName, description, materialCost, false);
    }

    protected RescueEquipment(String id, String displayName, String description, int materialCost, boolean permanent) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.materialCost = materialCost;
        this.permanent = permanent;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getMaterialCost() {
        return materialCost;
    }

    public boolean isPermanent() {
        return permanent;
    }

    protected boolean isWithinRange(Position from, Position to, int maxDistance) {
        return from != null && to != null && from.manhattanDistance(to) <= maxDistance;
    }

    public abstract ActionResult deploy(
            GridMap map,
            Rescuer rescuer,
            Position target,
            FloodSystem floodSystem,
            ScoreManager scoreManager
    );
}
