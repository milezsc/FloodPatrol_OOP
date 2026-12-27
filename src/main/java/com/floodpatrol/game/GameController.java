package com.floodpatrol.game;

import com.floodpatrol.model.Direction;
import com.floodpatrol.model.FloodSystem;
import com.floodpatrol.model.GridMap;
import com.floodpatrol.model.Inventory;
import com.floodpatrol.model.Level;
import com.floodpatrol.model.LevelFactory;
import com.floodpatrol.model.MapTile;
import com.floodpatrol.model.Position;
import com.floodpatrol.model.RescueEquipment;
import com.floodpatrol.model.Rescuer;
import com.floodpatrol.model.Resident;
import com.floodpatrol.model.ScoreManager;
import com.floodpatrol.model.TerrainType;

import java.util.ArrayList;
import java.util.List;

public class GameController {
    private Level currentLevel;
    private GridMap map;
    private Inventory inventory;
    private FloodSystem floodSystem;
    private ScoreManager scoreManager;
    private Rescuer activeRescuer;
    private int turnsUsed;
    private int campaignScoreBeforeLevel;
    private MissionStatus missionStatus;
    private String statusMessage;

    public GameController() {
        this.campaignScoreBeforeLevel = 0;
        startLevel(1);
    }

    public void startLevel(int levelNumber) {
        this.currentLevel = LevelFactory.createLevel(levelNumber);
        this.map = currentLevel.getMap();
        this.inventory = currentLevel.getInventory();
        this.floodSystem = new FloodSystem(0, currentLevel.getDangerPerTurn(), currentLevel.getFloodStages());
        this.floodSystem.initializeWarnings(map);
        this.scoreManager = new ScoreManager(currentLevel.getPointsPerRescue(), campaignScoreBeforeLevel);
        this.activeRescuer = map.getRescuers().get(0);
        this.turnsUsed = 0;
        this.missionStatus = MissionStatus.IN_PROGRESS;
        this.statusMessage = "Dispatched at EVAC SAFE. Step onto the moored Rescue Boat to start rooftop extractions.";
    }

    public void retryCurrentLevel() {
        startLevel(currentLevel.getLevelNumber());
    }

    public void advanceToNextLevel() {
        if (missionStatus == MissionStatus.VICTORY) {
            campaignScoreBeforeLevel = scoreManager.getTotalCampaignScore();
        }
        int next = Math.min(3, currentLevel.getLevelNumber() + 1);
        startLevel(next);
    }

    public boolean selectRescuer(String rescuerId) {
        Rescuer found = map.getRescuerById(rescuerId);
        if (found != null) {
            this.activeRescuer = found;
            this.statusMessage = "Selected " + found.getId() + " (" + found.getName() + ").";
            return true;
        }
        return false;
    }

    public ActionResult moveActiveRescuer(Direction direction) {
        if (missionStatus != MissionStatus.IN_PROGRESS) {
            return ActionResult.failure("The mission has already ended.");
        }

        Position previousPos = activeRescuer.getPosition();
        Position destination = previousPos.step(direction);
        if (!map.isInBounds(destination)) {
            statusMessage = "Cannot move beyond the barangay boundary.";
            return ActionResult.failure(statusMessage);
        }

        MapTile previousTile = map.getTile(previousPos);
        MapTile targetTile = map.getTile(destination);
        String moveNote;

        if (activeRescuer.isInBoat()) {
            if (targetTile.getTerrain() == TerrainType.EVACUATION_CENTER) {
                activeRescuer.setInBoat(false);
                previousTile.setHasParkedBoat(true);
                map.moveRescuerTo(activeRescuer, destination);
                moveNote = activeRescuer.getId() + " docked the Rescue Boat at " + previousPos + " and entered EVAC SAFE.";
            } else if (targetTile.canEnterByBoat()) {
                map.moveRescuerTo(activeRescuer, destination);
                moveNote = activeRescuer.getId() + " piloted the Rescue Boat to " + destination + ".";
            } else {
                statusMessage = targetTile.getMovementBlockReason(true);
                return ActionResult.failure(statusMessage);
            }
        } else {
            if (!targetTile.canEnterOnFoot()) {
                statusMessage = targetTile.getMovementBlockReason(false);
                return ActionResult.failure(statusMessage);
            }
            map.moveRescuerTo(activeRescuer, destination);
            if (targetTile.hasParkedBoat()) {
                targetTile.setHasParkedBoat(false);
                activeRescuer.setInBoat(true);
                moveNote = activeRescuer.getId() + " boarded the moored Rescue Boat at " + destination + "!";
            } else {
                moveNote = activeRescuer.getId() + " moved along the flooded street to " + destination + ".";
            }
        }

        String rescueNote = collectStreetResidentsOnTile(targetTile);
        String evacNote = processEvacuationIfAtSafeZone(targetTile);

        String fullMessage = moveNote;
        if (!rescueNote.isEmpty()) {
            fullMessage += " " + rescueNote;
        }
        if (!evacNote.isEmpty()) {
            fullMessage += " " + evacNote;
        }

        completeTurn(fullMessage);
        return ActionResult.success(statusMessage);
    }

    public ActionResult disembarkActiveRescuer() {
        if (missionStatus != MissionStatus.IN_PROGRESS) {
            return ActionResult.failure("The mission has already ended.");
        }
        if (!activeRescuer.isInBoat()) {
            statusMessage = activeRescuer.getId() + " is not currently in a Rescue Boat.";
            return ActionResult.failure(statusMessage);
        }

        Position currentPos = activeRescuer.getPosition();
        MapTile currentTile = map.getTile(currentPos);

        for (Direction dir : Direction.values()) {
            Position adj = currentPos.step(dir);
            if (map.isInBounds(adj)) {
                MapTile adjTile = map.getTile(adj);
                if (adjTile.canEnterOnFoot() && !adjTile.hasParkedBoat()) {
                    activeRescuer.setInBoat(false);
                    currentTile.setHasParkedBoat(true);
                    if (adjTile.getTerrain() != TerrainType.EVACUATION_CENTER && activeRescuer.getEscortedCount() > 1) {
                        Resident waitingResident = activeRescuer.releaseLastEscortedResident();
                        map.moveRescuerTo(activeRescuer, adj);
                        if (waitingResident != null) {
                            waitingResident.setPosition(adj);
                            adjTile.addResident(waitingResident);
                        }
                    } else {
                        map.moveRescuerTo(activeRescuer, adj);
                    }
                    String rescueNote = collectStreetResidentsOnTile(adjTile);
                    String evacNote = processEvacuationIfAtSafeZone(adjTile);
                    completeTurn(activeRescuer.getId() + " moored the Rescue Boat and disembarked at " + adj + "." + rescueNote + evacNote);
                    return ActionResult.success(statusMessage);
                }
            }
        }

        if (currentTile.getTerrain().isBaseWalkable() && activeRescuer.getEscortedCount() <= 1) {
            activeRescuer.setInBoat(false);
            currentTile.setHasParkedBoat(true);
            completeTurn(activeRescuer.getId() + " moored the Rescue Boat at " + currentPos + ".");
            return ActionResult.success(statusMessage);
        }

        statusMessage = "No clear adjacent street or safe dock to disembark right now.";
        return ActionResult.failure(statusMessage);
    }

    public ActionResult rescueAdjacentOrCurrentResident() {
        if (missionStatus != MissionStatus.IN_PROGRESS) {
            return ActionResult.failure("The mission has already ended.");
        }
        if (!activeRescuer.canEscortMore()) {
            statusMessage = activeRescuer.getId() + " is already at full capacity. Return to EVAC SAFE first!";
            return ActionResult.failure(statusMessage);
        }

        for (Direction dir : Direction.values()) {
            Position adj = activeRescuer.getPosition().step(dir);
            if (map.isInBounds(adj)) {
                MapTile tile = map.getTile(adj);
                for (Resident r : tile.getResidents()) {
                    if (r.isAwaitingRescue() && r.isOnRooftop()) {
                        return deployEquipment("LADDER", adj);
                    }
                }
            }
        }

        List<Position> candidates = new ArrayList<>();
        candidates.add(activeRescuer.getPosition());
        for (Direction dir : Direction.values()) {
            Position adj = activeRescuer.getPosition().step(dir);
            if (map.isInBounds(adj)) {
                candidates.add(adj);
            }
        }

        for (Position pos : candidates) {
            MapTile tile = map.getTile(pos);
            for (Resident r : tile.getResidents()) {
                if (r.isAwaitingRescue() && !r.isOnRooftop()) {
                    tile.removeResident(r);
                    activeRescuer.addEscortedResident(r);
                    map.getTile(activeRescuer.getPosition()).addResident(r);
                    String evacNote = processEvacuationIfAtSafeZone(map.getTile(activeRescuer.getPosition()));
                    completeTurn(activeRescuer.getId() + " is now escorting " + r.getName() + "." + evacNote);
                    return ActionResult.success(statusMessage);
                }
            }
        }

        statusMessage = "Pull alongside a house roof with a stranded resident to extract them.";
        return ActionResult.failure(statusMessage);
    }

    public ActionResult deployEquipment(String equipmentId, Position target) {
        if (missionStatus != MissionStatus.IN_PROGRESS) {
            return ActionResult.failure("The mission has already ended.");
        }
        RescueEquipment equipment = inventory.getEquipment(equipmentId);
        if (equipment == null) {
            statusMessage = "Unknown equipment type: " + equipmentId;
            return ActionResult.failure(statusMessage);
        }
        if (!inventory.hasAvailable(equipmentId)) {
            statusMessage = "No " + equipment.getDisplayName() + " remaining in inventory.";
            return ActionResult.failure(statusMessage);
        }

        ActionResult deploymentResult = equipment.deploy(map, activeRescuer, target, floodSystem, scoreManager);
        if (!deploymentResult.isSuccess()) {
            statusMessage = deploymentResult.getMessage();
            return deploymentResult;
        }

        inventory.consume(equipmentId);
        String evacNote = processEvacuationIfAtSafeZone(map.getTile(activeRescuer.getPosition()));
        completeTurn(deploymentResult.getMessage() + evacNote);
        return ActionResult.success(statusMessage);
    }

    public ActionResult endTurnWithoutAction() {
        if (missionStatus != MissionStatus.IN_PROGRESS) {
            return ActionResult.failure("The mission has already ended.");
        }
        completeTurn(activeRescuer.getId() + " held position and monitored flood conditions.");
        return ActionResult.success(statusMessage);
    }

    private String collectStreetResidentsOnTile(MapTile tile) {
        StringBuilder sb = new StringBuilder();
        for (Resident r : tile.getResidents()) {
            if (r.isAwaitingRescue() && !r.isOnRooftop() && activeRescuer.canEscortMore()) {
                activeRescuer.addEscortedResident(r);
                if (!sb.isEmpty()) {
                    sb.append(" ");
                }
                sb.append("Picked up ").append(r.getName()).append(".");
            }
        }
        return sb.toString();
    }

    private String processEvacuationIfAtSafeZone(MapTile tile) {
        if (tile.getTerrain() != TerrainType.EVACUATION_CENTER) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        if (activeRescuer.getEscortedCount() > 0) {
            List<Resident> evacuated = activeRescuer.evacuateAll();
            for (Resident r : evacuated) {
                tile.removeResident(r);
                scoreManager.recordRescue();
                sb.append(" ").append(r.getName()).append(" safely evacuated!");
            }
        }
        List<Resident> waitingOnSafeTile = new ArrayList<>(tile.getResidents());
        for (Resident r : waitingOnSafeTile) {
            if (!r.isEvacuated()) {
                r.markEvacuated();
                tile.removeResident(r);
                scoreManager.recordRescue();
                sb.append(" ").append(r.getName()).append(" safely evacuated!");
            }
        }
        return sb.toString();
    }

    private void completeTurn(String actionMessage) {
        turnsUsed++;
        floodSystem.advanceTurn(turnsUsed, map);

        String combined = actionMessage;
        if (!floodSystem.getLatestFloodAlert().isEmpty()) {
            combined += " [" + floodSystem.getLatestFloodAlert() + "]";
        }
        this.statusMessage = combined;

        if (map.getEvacuatedCount() >= currentLevel.getRequiredRescues()) {
            scoreManager.finalizeVictoryBonus(inventory);
            this.missionStatus = MissionStatus.VICTORY;
            this.statusMessage = "Mission Accomplished! All " + map.getEvacuatedCount() + " rooftop victims safely evacuated.";
        } else if (floodSystem.isCritical()) {
            this.missionStatus = MissionStatus.FAILED_DANGER;
            this.statusMessage = "Mission Failed: Danger Meter reached 100%.";
        } else if (turnsUsed >= currentLevel.getTurnLimit()) {
            this.missionStatus = MissionStatus.FAILED_TURNS;
            this.statusMessage = "Mission Failed: Turn limit exhausted before reaching the rescue target.";
        }
    }

    public Level getCurrentLevel() {
        return currentLevel;
    }

    public GridMap getMap() {
        return map;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public FloodSystem getFloodSystem() {
        return floodSystem;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public Rescuer getActiveRescuer() {
        return activeRescuer;
    }

    public int getTurnsUsed() {
        return turnsUsed;
    }

    public int getRemainingTurns() {
        return Math.max(0, currentLevel.getTurnLimit() - turnsUsed);
    }

    public MissionStatus getMissionStatus() {
        return missionStatus;
    }

    public String getStatusMessage() {
        return statusMessage;
    }
}
