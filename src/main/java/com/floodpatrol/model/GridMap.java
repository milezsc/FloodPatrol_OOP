package com.floodpatrol.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GridMap {
    private final int rows;
    private final int cols;
    private final MapTile[][] tiles;
    private final List<Rescuer> rescuers;
    private final List<Resident> residents;
    private final Set<Position> bonusObjectivePositions;

    public GridMap(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.tiles = new MapTile[rows][cols];
        this.rescuers = new ArrayList<>();
        this.residents = new ArrayList<>();
        this.bonusObjectivePositions = new HashSet<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                tiles[r][c] = new MapTile(new Position(r, c), TerrainType.GRASS);
            }
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public boolean isInBounds(Position pos) {
        return pos != null && pos.getRow() >= 0 && pos.getRow() < rows
                && pos.getCol() >= 0 && pos.getCol() < cols;
    }

    public MapTile getTile(Position pos) {
        if (!isInBounds(pos)) {
            throw new IllegalArgumentException("Position out of bounds: " + pos);
        }
        return tiles[pos.getRow()][pos.getCol()];
    }

    public MapTile getTile(int row, int col) {
        return getTile(new Position(row, col));
    }

    public void addRescuer(Rescuer rescuer) {
        rescuers.add(rescuer);
        getTile(rescuer.getPosition()).setRescuer(rescuer);
    }

    public List<Rescuer> getRescuers() {
        return Collections.unmodifiableList(rescuers);
    }

    public Rescuer getRescuerById(String id) {
        for (Rescuer r : rescuers) {
            if (r.getId().equalsIgnoreCase(id)) {
                return r;
            }
        }
        return null;
    }

    public void addResident(Resident resident) {
        residents.add(resident);
        getTile(resident.getPosition()).addResident(resident);
    }

    public List<Resident> getResidents() {
        return Collections.unmodifiableList(residents);
    }

    public int getEvacuatedCount() {
        int count = 0;
        for (Resident r : residents) {
            if (r.isEvacuated()) {
                count++;
            }
        }
        return count;
    }

    public int getTotalBoatCount(Inventory inventory) {
        int count = inventory.getQuantity("BOAT");
        for (Rescuer r : rescuers) {
            if (r.isInBoat()) {
                count++;
            }
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (tiles[r][c].hasParkedBoat()) {
                    count++;
                }
            }
        }
        return count;
    }

    public void addBonusObjectivePosition(Position pos) {
        bonusObjectivePositions.add(pos);
    }

    public boolean claimBonusObjective(Position pos) {
        return bonusObjectivePositions.remove(pos);
    }

    public void moveRescuerTo(Rescuer rescuer, Position destination) {
        MapTile oldTile = getTile(rescuer.getPosition());
        oldTile.setRescuer(null);
        for (Resident escorted : rescuer.getEscortedResidents()) {
            oldTile.removeResident(escorted);
        }

        rescuer.setPosition(destination);
        MapTile newTile = getTile(destination);
        newTile.setRescuer(rescuer);
        for (Resident escorted : rescuer.getEscortedResidents()) {
            newTile.addResident(escorted);
        }
    }
}
