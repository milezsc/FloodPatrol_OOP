package com.floodpatrol.model;

import java.util.Collections;
import java.util.List;

public class FloodStage {
    private final int triggerTurn;
    private final String announcement;
    private final List<Position> floodedPositions;
    private final boolean convertsToDeepWater;

    public FloodStage(int triggerTurn, String announcement, List<Position> floodedPositions, boolean convertsToDeepWater) {
        this.triggerTurn = triggerTurn;
        this.announcement = announcement;
        this.floodedPositions = List.copyOf(floodedPositions);
        this.convertsToDeepWater = convertsToDeepWater;
    }

    public int getTriggerTurn() {
        return triggerTurn;
    }

    public String getAnnouncement() {
        return announcement;
    }

    public List<Position> getFloodedPositions() {
        return Collections.unmodifiableList(floodedPositions);
    }

    public boolean isConvertsToDeepWater() {
        return convertsToDeepWater;
    }
}
