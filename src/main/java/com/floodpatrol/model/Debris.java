package com.floodpatrol.model;

public class Debris extends Obstacle {
    private final String debrisType;

    public Debris(String debrisType) {
        super("Road Debris", "Fallen branches and storm wreckage blocking the street.");
        this.debrisType = debrisType;
    }

    public String getDebrisType() {
        return debrisType;
    }

    public void clear() {
        setResolved(true);
    }

    @Override
    public boolean isPassableOnFoot() {
        return isResolved();
    }

    @Override
    public boolean isPassableByBoat() {
        return isResolved();
    }

    @Override
    public String getBlockedMessage(boolean inBoat) {
        return "Blocked by " + debrisType + ". Use Clearing Tools to remove it.";
    }
}
