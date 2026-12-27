package com.floodpatrol.model;

public class DeepWater extends Obstacle {
    public DeepWater() {
        super("Deep Floodwater", "Fast-moving deep water impassable on foot.");
    }

    @Override
    public boolean isPassableOnFoot() {
        return false;
    }

    @Override
    public boolean isPassableByBoat() {
        return true;
    }

    @Override
    public String getBlockedMessage(boolean inBoat) {
        return "Water is too deep to wade through. Board or deploy a Rescue Boat.";
    }
}
