package com.floodpatrol.model;

public class Resident {
    private final String id;
    private final String name;
    private Position position;
    private boolean onRooftop;
    private boolean rescued;
    private boolean evacuated;
    private boolean floodPenaltyApplied;

    public Resident(String id, String name, Position position, boolean onRooftop) {
        this.id = id;
        this.name = name;
        this.position = position;
        this.onRooftop = onRooftop;
        this.rescued = false;
        this.evacuated = false;
        this.floodPenaltyApplied = false;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public boolean isOnRooftop() {
        return onRooftop;
    }

    public void bringDownFromRooftop(Position landingPosition) {
        this.onRooftop = false;
        this.position = landingPosition;
    }

    public boolean isRescued() {
        return rescued;
    }

    public void setRescued(boolean rescued) {
        this.rescued = rescued;
    }

    public boolean isEvacuated() {
        return evacuated;
    }

    public void markEvacuated() {
        this.evacuated = true;
        this.rescued = false;
    }

    public boolean isFloodPenaltyApplied() {
        return floodPenaltyApplied;
    }

    public void markFloodPenaltyApplied() {
        this.floodPenaltyApplied = true;
    }

    public boolean isAwaitingRescue() {
        return !rescued && !evacuated;
    }
}
