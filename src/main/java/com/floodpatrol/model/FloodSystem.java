package com.floodpatrol.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FloodSystem {
    public static final int MAX_DANGER = 100;
    public static final int RESIDENT_FLOOD_PENALTY = 10;

    private int dangerMeter;
    private final int dangerPerTurn;
    private final List<FloodStage> stages;
    private String latestFloodAlert;

    public FloodSystem(int initialDanger, int dangerPerTurn, List<FloodStage> stages) {
        this.dangerMeter = Math.max(0, Math.min(MAX_DANGER, initialDanger));
        this.dangerPerTurn = dangerPerTurn;
        this.stages = new ArrayList<>(stages);
        this.latestFloodAlert = "";
    }

    public int getDangerMeter() {
        return dangerMeter;
    }

    public int getDangerPerTurn() {
        return dangerPerTurn;
    }

    public List<FloodStage> getStages() {
        return Collections.unmodifiableList(stages);
    }

    public String getLatestFloodAlert() {
        return latestFloodAlert;
    }

    public void initializeWarnings(GridMap map) {
        for (FloodStage stage : stages) {
            if (stage.getTriggerTurn() <= 2) {
                markStageWarnings(map, stage);
            }
        }
    }

    public void advanceTurn(int currentTurn, GridMap map) {
        latestFloodAlert = "";
        increaseDanger(dangerPerTurn);

        for (FloodStage stage : stages) {
            if (stage.getTriggerTurn() == currentTurn + 1 || stage.getTriggerTurn() == currentTurn + 2) {
                markStageWarnings(map, stage);
            }
            if (stage.getTriggerTurn() == currentTurn) {
                applyFloodStage(map, stage);
                latestFloodAlert = stage.getAnnouncement();
            }
        }

        for (Resident resident : map.getResidents()) {
            if (resident.isAwaitingRescue() && !resident.isOnRooftop() && !resident.isFloodPenaltyApplied()) {
                MapTile tile = map.getTile(resident.getPosition());
                if (tile.isSurgeFlooded()) {
                    resident.markFloodPenaltyApplied();
                    increaseDanger(RESIDENT_FLOOD_PENALTY);
                    latestFloodAlert = "Flash surge reached " + resident.getName() + "! Danger +10.";
                }
            }
        }
    }

    private void markStageWarnings(GridMap map, FloodStage stage) {
        for (Position pos : stage.getFloodedPositions()) {
            if (map.isInBounds(pos)) {
                MapTile tile = map.getTile(pos);
                if (!tile.isSurgeFlooded() && !tile.getTerrain().isBuilding()
                        && tile.getTerrain() != TerrainType.EVACUATION_CENTER) {
                    tile.setFloodWarning(true);
                }
            }
        }
    }

    private void applyFloodStage(GridMap map, FloodStage stage) {
        for (Position pos : stage.getFloodedPositions()) {
            if (!map.isInBounds(pos)) {
                continue;
            }
            MapTile tile = map.getTile(pos);
            if (tile.getTerrain().isBuilding() || tile.getTerrain() == TerrainType.EVACUATION_CENTER) {
                continue;
            }
            tile.setSurgeFlooded(true);
            if (stage.isConvertsToDeepWater() && tile.getObstacle() == null) {
                tile.setObstacle(new DeepWater());
            }
        }
    }

    public void increaseDanger(int amount) {
        dangerMeter = Math.min(MAX_DANGER, Math.max(0, dangerMeter + amount));
    }

    public boolean isCritical() {
        return dangerMeter >= MAX_DANGER;
    }
}
