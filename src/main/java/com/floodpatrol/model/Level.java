package com.floodpatrol.model;

import java.util.Collections;
import java.util.List;

public class Level {
    private final int levelNumber;
    private final String name;
    private final String difficulty;
    private final String situationDescription;
    private final String objectiveDescription;
    private final String mapWarnings;
    private final int requiredRescues;
    private final int turnLimit;
    private final int dangerPerTurn;
    private final int pointsPerRescue;
    private final GridMap map;
    private final Inventory inventory;
    private final List<FloodStage> floodStages;

    public Level(
            int levelNumber,
            String name,
            String difficulty,
            String situationDescription,
            String objectiveDescription,
            String mapWarnings,
            int requiredRescues,
            int turnLimit,
            int dangerPerTurn,
            int pointsPerRescue,
            GridMap map,
            Inventory inventory,
            List<FloodStage> floodStages
    ) {
        this.levelNumber = levelNumber;
        this.name = name;
        this.difficulty = difficulty;
        this.situationDescription = situationDescription;
        this.objectiveDescription = objectiveDescription;
        this.mapWarnings = mapWarnings;
        this.requiredRescues = requiredRescues;
        this.turnLimit = turnLimit;
        this.dangerPerTurn = dangerPerTurn;
        this.pointsPerRescue = pointsPerRescue;
        this.map = map;
        this.inventory = inventory;
        this.floodStages = List.copyOf(floodStages);
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public String getName() {
        return name;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getSituationDescription() {
        return situationDescription;
    }

    public String getObjectiveDescription() {
        return objectiveDescription;
    }

    public String getMapWarnings() {
        return mapWarnings;
    }

    public int getRequiredRescues() {
        return requiredRescues;
    }

    public int getTurnLimit() {
        return turnLimit;
    }

    public int getDangerPerTurn() {
        return dangerPerTurn;
    }

    public int getPointsPerRescue() {
        return pointsPerRescue;
    }

    public GridMap getMap() {
        return map;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public List<FloodStage> getFloodStages() {
        return Collections.unmodifiableList(floodStages);
    }
}
