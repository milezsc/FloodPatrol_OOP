package com.floodpatrol.model;

public abstract class Obstacle {
    private final String name;
    private final String description;
    private boolean resolved;

    protected Obstacle(String name, String description) {
        this.name = name;
        this.description = description;
        this.resolved = false;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isResolved() {
        return resolved;
    }

    protected void setResolved(boolean resolved) {
        this.resolved = resolved;
    }

    public abstract boolean isPassableOnFoot();

    public abstract boolean isPassableByBoat();

    public abstract String getBlockedMessage(boolean inBoat);
}
