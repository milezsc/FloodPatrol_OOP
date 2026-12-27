package com.floodpatrol.model;

public class DamagedBridge extends Obstacle {
    public DamagedBridge() {
        super("Damaged Bridge", "Collapsed wooden span requiring a Rescue Rope line.");
    }

    public void secureWithRope() {
        setResolved(true);
    }

    @Override
    public boolean isPassableOnFoot() {
        return isResolved();
    }

    @Override
    public boolean isPassableByBoat() {
        return false;
    }

    @Override
    public String getBlockedMessage(boolean inBoat) {
        if (inBoat) {
            return "Boats cannot pass through damaged bridge pilings.";
        }
        return "The bridge is damaged. Deploy a Rescue Rope to cross safely.";
    }
}
