package model;

/**
 * Raises the water and tracks the Danger Meter (always between 0 and 100).
 * Every turn the danger goes up by a fixed amount. Each unrescued resident that the water
 * touches adds an extra 10 danger, once.
 */
public class FloodSystem {
    private static final int MAX_DANGER = 100;
    private static final int TOUCH_PENALTY = 10;

    private final int dangerPerTurn;
    private final int riseInterval;
    private int dangerLevel;
    private int waterLevel;
    private int turnCounter;
    private String lastReport = "";

    public FloodSystem(int dangerPerTurn, int riseInterval) {
        this.dangerPerTurn = dangerPerTurn;
        this.riseInterval = Math.max(1, riseInterval);
    }

    /** Advances the flood by one turn and updates tiles, residents and the Danger Meter. */
    public void advanceTurn(GridMap map) {
        turnCounter++;
        raiseDanger(dangerPerTurn);
        StringBuilder report = new StringBuilder("Danger +" + dangerPerTurn + ".");

        if (turnCounter % riseInterval == 0) {
            waterLevel++;
            report.append(" The water rose.");
        }
        int newlyFlooded = 0;
        for (MapTile tile : map.getAllTiles()) {
            if (tile.updateFlood(waterLevel)) {
                newlyFlooded++;
            }
            tile.tickProtection();
        }
        if (newlyFlooded > 0) {
            report.append(" ").append(newlyFlooded).append(newlyFlooded == 1 ? " tile flooded." : " tiles flooded.");
        }
        for (Resident resident : map.getResidents()) {
            if (resident.checkTouchedByWater(waterLevel)) {
                raiseDanger(TOUCH_PENALTY);
                report.append(" Water reached ").append(resident.getName()).append("! Danger +").append(TOUCH_PENALTY).append(".");
            }
        }
        lastReport = report.toString();
    }

    /** Raises (or lowers, with a negative number) the danger. The value is kept between 0 and 100. */
    public void raiseDanger(int amount) {
        dangerLevel = Math.max(0, Math.min(MAX_DANGER, dangerLevel + amount));
    }

    public int getDangerLevel() {
        return dangerLevel;
    }

    public int getMaxDanger() {
        return MAX_DANGER;
    }

    public boolean isCritical() {
        return dangerLevel >= MAX_DANGER;
    }

    public int getWaterLevel() {
        return waterLevel;
    }

    public int getDangerPerTurn() {
        return dangerPerTurn;
    }

    public int getTurnsUntilNextRise() {
        return riseInterval - (turnCounter % riseInterval);
    }

    public String getLastReport() {
        return lastReport;
    }
}
