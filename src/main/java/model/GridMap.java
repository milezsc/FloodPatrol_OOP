package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The board. Stores the tiles and knows where every rescuer and resident is. */
public class GridMap {
    private final int width;
    private final int height;
    private final MapTile[][] tiles;
    private final List<Rescuer> rescuers = new ArrayList<>();
    private final List<Resident> residents = new ArrayList<>();

    public GridMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.tiles = new MapTile[height][width];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isInside(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    public void setTile(int x, int y, MapTile tile) {
        tiles[y][x] = tile;
    }

    /** Returns the tile, or null if the position is outside the map. */
    public MapTile getTile(int x, int y) {
        return isInside(x, y) ? tiles[y][x] : null;
    }

    public List<MapTile> getAllTiles() {
        List<MapTile> all = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                all.add(tiles[y][x]);
            }
        }
        return all;
    }

    public List<Rescuer> getRescuers() {
        return Collections.unmodifiableList(rescuers);
    }

    public List<Resident> getResidents() {
        return Collections.unmodifiableList(residents);
    }

    public void addRescuer(Rescuer rescuer, int x, int y) {
        rescuers.add(rescuer);
        rescuer.moveTo(getTile(x, y));
    }

    public void addResident(Resident resident, int x, int y) {
        MapTile tile = getTile(x, y);
        residents.add(resident);
        resident.setPosition(tile);
        tile.setResident(resident);
    }

    public Rescuer getRescuerAt(int x, int y) {
        for (Rescuer rescuer : rescuers) {
            MapTile position = rescuer.getPosition();
            if (position.getX() == x && position.getY() == y) {
                return rescuer;
            }
        }
        return null;
    }

    public int countRescued() {
        int count = 0;
        for (Resident resident : residents) {
            if (resident.isRescued()) {
                count++;
            }
        }
        return count;
    }

    /** Moves a rescuer one tile. Throws InvalidMoveException when the rules do not allow it. */
    public void moveRescuer(Rescuer rescuer, int x, int y) throws InvalidMoveException {
        MapTile target = getTile(x, y);
        if (target == null) {
            throw new InvalidMoveException("That tile is outside the map.");
        }
        if (rescuer.getPosition().distanceTo(target) != 1) {
            throw new InvalidMoveException("A rescuer can only move one tile at a time (up, down, left or right).");
        }
        if (target.getState() == TileState.OCCUPIED) {
            throw new InvalidMoveException("Another rescuer is already standing there.");
        }
        if (!target.allowsEntry(rescuer)) {
            throw new InvalidMoveException(target.getEntryProblem(rescuer));
        }
        rescuer.moveTo(target);
    }
}
