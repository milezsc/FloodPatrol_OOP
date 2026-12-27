package com.floodpatrol.model;

public class ScoreManager {
    public static final int OBJECTIVE_BONUS_POINTS = 50;
    public static final int UNUSED_EQUIPMENT_POINTS = 10;

    private final int pointsPerRescue;
    private int levelScore;
    private int priorCampaignScore;
    private int objectivesCompleted;
    private boolean completionBonusApplied;

    public ScoreManager(int pointsPerRescue, int priorCampaignScore) {
        this.pointsPerRescue = pointsPerRescue;
        this.priorCampaignScore = priorCampaignScore;
        this.levelScore = 0;
        this.objectivesCompleted = 0;
        this.completionBonusApplied = false;
    }

    public int getPointsPerRescue() {
        return pointsPerRescue;
    }

    public int getLevelScore() {
        return levelScore;
    }

    public int getTotalCampaignScore() {
        return priorCampaignScore + levelScore;
    }

    public int getObjectivesCompleted() {
        return objectivesCompleted;
    }

    public void recordRescue() {
        levelScore += pointsPerRescue;
    }

    public void recordObjectiveCompleted() {
        objectivesCompleted++;
        levelScore += OBJECTIVE_BONUS_POINTS;
    }

    public void finalizeVictoryBonus(Inventory inventory) {
        if (!completionBonusApplied) {
            levelScore += inventory.getTotalRemainingUnits() * UNUSED_EQUIPMENT_POINTS;
            completionBonusApplied = true;
        }
    }
}
