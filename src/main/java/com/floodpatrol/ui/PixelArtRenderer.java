package com.floodpatrol.ui;

import com.floodpatrol.model.DamagedBridge;
import com.floodpatrol.model.Debris;
import com.floodpatrol.model.DeepWater;
import com.floodpatrol.model.GridMap;
import com.floodpatrol.model.MapTile;
import com.floodpatrol.model.Obstacle;
import com.floodpatrol.model.Position;
import com.floodpatrol.model.Rescuer;
import com.floodpatrol.model.Resident;
import com.floodpatrol.model.TerrainType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.HashSet;
import java.util.Set;

public class PixelArtRenderer {
    private static final Color MEADOW_BASE = Color.web("#5B943D");
    private static final Color MEADOW_LIGHT = Color.web("#71AB4E");
    private static final Color MEADOW_DARK = Color.web("#487A2F");
    private static final Color ROAD_BASE = Color.web("#EAD7AB");
    private static final Color ROAD_STONE = Color.web("#D6BE8A");
    private static final Color ROAD_MORTAR = Color.web("#9A7F52");
    private static final Color ROAD_CURB = Color.web("#5A4326");
    private static final Color FLOOD_CONTINUOUS = Color.rgb(22, 92, 160, 0.43);
    private static final Color FLOOD_SURGE = Color.rgb(14, 62, 130, 0.65);
    private static final Color WATER_DEEP = Color.web("#144D94");
    private static final Color WATER_DEEP_MID = Color.web("#236CC2");
    private static final Color WATER_FOAM = Color.rgb(235, 248, 255, 0.88);

    public void renderMap(
            GraphicsContext gc,
            GridMap map,
            Rescuer activeRescuer,
            Position hoveredTile,
            Set<Position> highlightedTargets,
            String pendingToolId,
            boolean showGridOverlay,
            boolean showRain,
            double elapsedSeconds
    ) {
        int rows = map.getRows();
        int cols = map.getCols();
        double canvasWidth = gc.getCanvas().getWidth();
        double canvasHeight = gc.getCanvas().getHeight();

        gc.setImageSmoothing(false);
        gc.setFill(Color.web("#1D3B30"));
        gc.fillRect(0, 0, canvasWidth, canvasHeight);

        double tileSize = Math.floor(Math.min(canvasWidth / cols, canvasHeight / rows));
        double offsetX = Math.floor((canvasWidth - tileSize * cols) / 2.0);
        double offsetY = Math.floor((canvasHeight - tileSize * rows) / 2.0);

        renderGroundLayer(gc, map, offsetX, offsetY, tileSize, elapsedSeconds);
        renderSceneryUnderFloodLayer(gc, map, offsetX, offsetY, tileSize);
        renderUnifiedBarangayFloodLayer(gc, map, offsetX, offsetY, tileSize, elapsedSeconds);
        renderStructuresAndHouses(gc, map, activeRescuer, offsetX, offsetY, tileSize, elapsedSeconds);
        renderObstaclesAndFortifications(gc, map, offsetX, offsetY, tileSize, elapsedSeconds);
        renderEntityLayer(gc, map, activeRescuer, offsetX, offsetY, tileSize, elapsedSeconds);
        renderInteractionLayer(gc, map, hoveredTile, highlightedTargets, pendingToolId, showGridOverlay, offsetX, offsetY, tileSize, elapsedSeconds);

        if (showRain) {
            renderRainfallOverlay(gc, canvasWidth, canvasHeight, elapsedSeconds);
        }
    }

    public void renderBoatPreview(GraphicsContext gc, Rescuer activeRescuer, int sparePackBoats) {
        double w = gc.getCanvas().getWidth();
        double h = gc.getCanvas().getHeight();
        gc.setFill(Color.web("#102230"));
        gc.fillRect(0, 0, w, h);

        gc.setFill(Color.rgb(26, 108, 184, 0.55));
        gc.fillRect(0, h * 0.54, w, h * 0.46);
        gc.setFill(WATER_FOAM);
        gc.fillRect(8, h * 0.54, w - 16, 2);

        double boatX = 10;
        double boatY = 8;
        double boatW = 86;
        double boatH = 34;

        gc.setFill(Color.web("#16324A"));
        gc.fillRoundRect(boatX, boatY + 4, boatW, boatH - 4, 16, 16);
        gc.setFill(Color.web("#F77F00"));
        gc.fillRoundRect(boatX + 2, boatY + 2, boatW - 4, boatH - 6, 14, 14);
        gc.setFill(Color.web("#FCBF49"));
        gc.fillRoundRect(boatX + 7, boatY + 4, boatW - 14, 4, 4, 4);
        gc.setFill(Color.web("#334E68"));
        gc.fillRoundRect(boatX + 10, boatY + 9, boatW - 22, boatH - 17, 8, 8);

        gc.setFill(Color.web("#1D3557"));
        gc.fillRect(boatX - 4, boatY + 11, 8, 12);

        gc.setFill(Color.web("#FFFFFF"));
        gc.fillOval(boatX + boatW - 17, boatY + 10, 10, 10);
        gc.setFill(Color.web("#E63946"));
        gc.fillRect(boatX + boatW - 13, boatY + 10, 2.5, 10);
        gc.fillRect(boatX + boatW - 17, boatY + 14, 10, 2.5);

        boolean activeInBoat = activeRescuer != null && activeRescuer.isInBoat();
        int passengers = activeInBoat ? activeRescuer.getEscortedCount() : 0;

        if (activeInBoat) {
            drawMiniBoatOccupant(gc, boatX + 13, boatY + 5, Color.web("#F77F00"), Color.web("#D62828"));
            if (passengers >= 1) {
                drawMiniBoatOccupant(gc, boatX + 31, boatY + 6, Color.web("#E63946"), Color.web("#2B2D42"));
            }
            if (passengers >= 2) {
                drawMiniBoatOccupant(gc, boatX + 48, boatY + 6, Color.web("#06D6A0"), Color.web("#2B2D42"));
            }
        }

        gc.setFont(Font.font("Monospace", FontWeight.BOLD, 10));
        gc.setFill(activeInBoat ? Color.web("#06D6A0") : Color.web("#FFD166"));
        String line1 = activeInBoat
                ? "HELM ACTIVE (" + passengers + "/2 SEATS)"
                : "BOAT MOORED AT EXIT";
        gc.fillText(line1, 104, 21);

        gc.setFont(Font.font("Monospace", FontWeight.NORMAL, 9.5));
        gc.setFill(Color.web("#A8DADC"));
        String line2 = activeInBoat
                ? "Cap: R1 + 2 Roof Victims"
                : "Step onto boat to board";
        gc.fillText(line2, 104, 36);
    }

    private void drawMiniBoatOccupant(GraphicsContext gc, double x, double y, Color vestColor, Color hatColor) {
        gc.setFill(vestColor);
        gc.fillRect(x, y + 7, 10, 8);
        gc.setFill(Color.web("#F1C27D"));
        gc.fillRect(x + 2, y + 2, 6, 5);
        gc.setFill(hatColor);
        gc.fillRect(x + 1, y, 8, 2.5);
    }

    private void renderGroundLayer(
            GraphicsContext gc,
            GridMap map,
            double offsetX,
            double offsetY,
            double tileSize,
            double elapsedSeconds
    ) {
        int rows = map.getRows();
        int cols = map.getCols();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                double x = offsetX + c * tileSize;
                double y = offsetY + r * tileSize;
                MapTile tile = map.getTile(r, c);
                TerrainType terrain = tile.getTerrain();

                drawMeadowTile(gc, x, y, tileSize, r, c);

                if (terrain == TerrainType.ROAD || terrain == TerrainType.SIDEWALK || terrain == TerrainType.RIVER_BANK) {
                    drawCobblestoneRoad(gc, map, r, c, x, y, tileSize);
                } else if (terrain == TerrainType.EVACUATION_CENTER) {
                    drawEvacuationPlazaTile(gc, map, r, c, x, y, tileSize);
                } else if (terrain == TerrainType.WATER_CHANNEL) {
                    drawDeepRiverTile(gc, map, r, c, x, y, tileSize, elapsedSeconds);
                }
            }
        }
    }

    private void drawMeadowTile(GraphicsContext gc, double x, double y, double size, int r, int c) {
        gc.setFill(MEADOW_BASE);
        gc.fillRect(x, y, size, size);

        int hash = (r * 31 + c * 17) & 7;
        gc.setFill(hash % 2 == 0 ? MEADOW_LIGHT : MEADOW_DARK);
        double px = Math.max(2, Math.floor(size / 16.0));
        gc.fillRect(x + px * (2 + hash), y + px * 3, px * 2, px);
        gc.fillRect(x + px * 4, y + px * (9 + (hash % 4)), px, px * 2);
        gc.fillRect(x + px * 11, y + px * 12, px * 2, px);
        if (hash == 1 || hash == 5) {
            gc.setFill(Color.web("#E9D86B"));
            gc.fillRect(x + px * 11, y + px * 5, px * 1.4, px * 1.4);
        }
    }

    private void drawCobblestoneRoad(
            GraphicsContext gc,
            GridMap map,
            int r,
            int c,
            double x,
            double y,
            double size
    ) {
        double p = Math.max(2, Math.floor(size / 16.0));
        gc.setFill(ROAD_BASE);
        gc.fillRect(x, y, size, size);

        gc.setFill(ROAD_MORTAR);
        for (int rowIdx = 0; rowIdx < 4; rowIdx++) {
            double sy = y + rowIdx * (size / 4.0);
            gc.fillRect(x, sy, size, Math.max(1, p * 0.55));
            double shift = (rowIdx % 2 == 0) ? 0 : size / 4.0;
            for (int colIdx = 0; colIdx < 3; colIdx++) {
                double sx = x + shift + colIdx * (size / 2.0);
                if (sx < x + size) {
                    gc.fillRect(sx, sy, Math.max(1, p * 0.55), size / 4.0);
                }
            }
        }

        gc.setFill(ROAD_STONE);
        gc.fillRect(x + p * 2, y + p * 2, p * 4, p * 2);
        gc.fillRect(x + p * 9, y + p * 6, p * 4, p * 2);
        gc.fillRect(x + p * 3, y + p * 10, p * 5, p * 2);

        gc.setFill(ROAD_CURB);
        if (!isWalkablePath(map, r - 1, c)) {
            gc.fillRect(x, y, size, p * 1.35);
        }
        if (!isWalkablePath(map, r + 1, c)) {
            gc.fillRect(x, y + size - p * 1.35, size, p * 1.35);
        }
        if (!isWalkablePath(map, r, c - 1)) {
            gc.fillRect(x, y, p * 1.35, size);
        }
        if (!isWalkablePath(map, r, c + 1)) {
            gc.fillRect(x + size - p * 1.35, y, p * 1.35, size);
        }

        if (map.getTile(r, c).getTerrain() == TerrainType.RIVER_BANK) {
            gc.setFill(Color.web("#7B5A3C"));
            gc.fillRect(x + p * 2, y + p * 2, size - p * 4, p * 2);
            gc.fillRect(x + p * 2, y + size - p * 4, size - p * 4, p * 2);
        }
    }

    private boolean isWalkablePath(GridMap map, int r, int c) {
        Position pos = new Position(r, c);
        if (!map.isInBounds(pos)) {
            return false;
        }
        TerrainType t = map.getTile(pos).getTerrain();
        return t == TerrainType.ROAD || t == TerrainType.SIDEWALK || t == TerrainType.RIVER_BANK || t == TerrainType.EVACUATION_CENTER;
    }

    private void drawEvacuationPlazaTile(
            GraphicsContext gc,
            GridMap map,
            int r,
            int c,
            double x,
            double y,
            double size
    ) {
        double p = Math.max(2, Math.floor(size / 16.0));
        gc.setFill(Color.web("#F7EFE0"));
        gc.fillRect(x, y, size, size);

        gc.setStroke(Color.web("#D4C5A9"));
        gc.setLineWidth(1);
        gc.strokeRect(x + 1, y + 1, size - 2, size - 2);

        Position above = new Position(r - 1, c);
        if (!map.isInBounds(above) || map.getTile(above).getTerrain() != TerrainType.EVACUATION_CENTER) {
            gc.setFill(Color.web("#6B533B"));
            gc.fillRect(x, y, size, p * 2.2);
        }
        Position below = new Position(r + 1, c);
        if (!map.isInBounds(below) || map.getTile(below).getTerrain() != TerrainType.EVACUATION_CENTER) {
            gc.setFill(Color.web("#523D2A"));
            gc.fillRect(x, y + size - p * 2.8, size, p * 2.8);
            gc.setFill(Color.web("#A38564"));
            gc.fillRect(x, y + size - p * 4.0, size, p * 1.2);
        }
        Position right = new Position(r, c + 1);
        if (map.isInBounds(right) && map.getTile(right).getTerrain() == TerrainType.ROAD) {
            gc.setFill(Color.web("#C9B896"));
            gc.fillRect(x + size - p * 2.8, y + p * 2, p * 2.8, size - p * 4);
            gc.setFill(Color.web("#7B664A"));
            gc.fillRect(x + size - p * 1.6, y + p * 2, 1.6, size - p * 4);
        }
    }

    private void drawDeepRiverTile(
            GraphicsContext gc,
            GridMap map,
            int r,
            int c,
            double x,
            double y,
            double size,
            double elapsedSeconds
    ) {
        double p = Math.max(2, Math.floor(size / 16.0));
        gc.setFill(WATER_DEEP);
        gc.fillRect(x, y, size, size);

        gc.setFill(WATER_DEEP_MID);
        double waveOffset = Math.sin(elapsedSeconds * 2.6 + r * 0.9 + c * 0.6) * p * 1.6;
        gc.fillRect(x + p * 2 + waveOffset, y + p * 4, p * 5, p);
        gc.fillRect(x + p * 7 - waveOffset, y + p * 11, p * 6, p);

        Position left = new Position(r, c - 1);
        if (map.isInBounds(left) && map.getTile(left).getTerrain() != TerrainType.WATER_CHANNEL) {
            gc.setFill(Color.web("#6E543A"));
            gc.fillRect(x, y, p * 1.8, size);
            gc.setFill(WATER_FOAM);
            gc.fillRect(x + p * 1.8, y, p * 0.9, size);
        }
        Position right = new Position(r, c + 1);
        if (map.isInBounds(right) && map.getTile(right).getTerrain() != TerrainType.WATER_CHANNEL) {
            gc.setFill(Color.web("#6E543A"));
            gc.fillRect(x + size - p * 1.8, y, p * 1.8, size);
            gc.setFill(WATER_FOAM);
            gc.fillRect(x + size - p * 2.7, y, p * 0.9, size);
        }
    }

    private void renderSceneryUnderFloodLayer(
            GraphicsContext gc,
            GridMap map,
            double offsetX,
            double offsetY,
            double tileSize
    ) {
        int rows = map.getRows();
        int cols = map.getCols();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                MapTile tile = map.getTile(r, c);
                double x = offsetX + c * tileSize;
                double y = offsetY + r * tileSize;

                if (tile.getTerrain() == TerrainType.GRASS
                        && tile.getObstacle() == null
                        && tile.getRescuer() == null
                        && tile.getResidents().isEmpty()
                        && !hasAdjacentBuilding(map, r, c)) {
                    int pattern = (r * 7 + c * 13) % 6;
                    if (pattern == 0 || pattern == 3) {
                        drawPokemonTree(gc, x, y, tileSize, (r + c) % 3 == 0);
                    } else if (pattern == 1) {
                        drawBushCluster(gc, x, y, tileSize);
                    } else if (pattern == 4) {
                        drawWoodenFence(gc, x, y, tileSize);
                    }
                }
            }
        }
    }

    private void renderUnifiedBarangayFloodLayer(
            GraphicsContext gc,
            GridMap map,
            double offsetX,
            double offsetY,
            double tileSize,
            double elapsedSeconds
    ) {
        int rows = map.getRows();
        int cols = map.getCols();
        double p = Math.max(2, Math.floor(tileSize / 16.0));

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                MapTile tile = map.getTile(r, c);
                if (!tile.isFlooded()
                        || tile.getTerrain() == TerrainType.WATER_CHANNEL
                        || tile.getTerrain() == TerrainType.EVACUATION_CENTER) {
                    continue;
                }

                double x = offsetX + c * tileSize;
                double y = offsetY + r * tileSize;

                gc.setFill(tile.isSurgeFlooded() ? FLOOD_SURGE : FLOOD_CONTINUOUS);
                gc.fillRect(x, y, tileSize, tileSize);

                if (!isTileInUnifiedFlood(map, r - 1, c)) {
                    gc.setFill(WATER_FOAM);
                    gc.fillRect(x, y, tileSize, Math.max(2.2, p * 1.1));
                }
                if (!isTileInUnifiedFlood(map, r + 1, c)) {
                    gc.setFill(WATER_FOAM);
                    gc.fillRect(x, y + tileSize - Math.max(2.2, p * 1.1), tileSize, Math.max(2.2, p * 1.1));
                }
                if (!isTileInUnifiedFlood(map, r, c - 1)) {
                    gc.setFill(WATER_FOAM);
                    gc.fillRect(x, y, Math.max(2.2, p * 1.1), tileSize);
                }
                if (!isTileInUnifiedFlood(map, r, c + 1)) {
                    gc.setFill(WATER_FOAM);
                    gc.fillRect(x + tileSize - Math.max(2.2, p * 1.1), y, Math.max(2.2, p * 1.1), tileSize);
                }

                double drift = Math.sin(elapsedSeconds * 2.4 + r * 0.65 + c * 0.45) * p * 1.7;
                if ((r + c) % 2 == 0) {
                    gc.setFill(Color.rgb(220, 242, 255, 0.36));
                    gc.fillRect(x + p * 2.5 + drift, y + p * 4.5, p * 5.5, Math.max(1.5, p * 0.65));
                }
                if ((r * 2 + c) % 3 == 0) {
                    gc.setFill(Color.rgb(220, 242, 255, 0.28));
                    gc.fillRect(x + p * 6 - drift, y + p * 11, p * 5, Math.max(1.5, p * 0.65));
                }
                if (tile.getTerrain() == TerrainType.ROAD && (r * 5 + c * 3) % 8 == 0) {
                    gc.setFill(Color.web("#7A5434"));
                    gc.fillRect(x + p * 4 + drift, y + p * 7.5, p * 4.5, p * 1.1);
                }
            }
        }
    }

    private boolean isTileInUnifiedFlood(GridMap map, int r, int c) {
        Position pos = new Position(r, c);
        if (!map.isInBounds(pos)) {
            return true;
        }
        MapTile t = map.getTile(pos);
        return t.isFlooded() && t.getTerrain() != TerrainType.EVACUATION_CENTER;
    }

    private void renderStructuresAndHouses(
            GraphicsContext gc,
            GridMap map,
            Rescuer activeRescuer,
            double offsetX,
            double offsetY,
            double tileSize,
            double elapsedSeconds
    ) {
        int rows = map.getRows();
        int cols = map.getCols();
        Set<Position> visitedHouseTiles = new HashSet<>();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Position pos = new Position(r, c);
                MapTile tile = map.getTile(pos);
                if (tile.getTerrain() == TerrainType.HOUSE_ROOF && !visitedHouseTiles.contains(pos)) {
                    int widthCols = 1;
                    while (c + widthCols < cols
                            && map.getTile(r, c + widthCols).getTerrain() == TerrainType.HOUSE_ROOF
                            && !visitedHouseTiles.contains(new Position(r, c + widthCols))) {
                        widthCols++;
                    }
                    int heightRows = 1;
                    if (r + 1 < rows && map.getTile(r + 1, c).getTerrain() == TerrainType.HOUSE_FOUNDATION) {
                        heightRows = 2;
                    }
                    for (int hr = r; hr < r + heightRows; hr++) {
                        for (int hc = c; hc < c + widthCols; hc++) {
                            visitedHouseTiles.add(new Position(hr, hc));
                        }
                    }
                    drawHalfFloodedHouse(
                            gc,
                            r,
                            c,
                            widthCols,
                            heightRows,
                            tile.getHouseVariant(),
                            offsetX,
                            offsetY,
                            tileSize,
                            elapsedSeconds
                    );
                }
            }
        }

        drawEvacuationLandmark(gc, map, activeRescuer, offsetX, offsetY, tileSize, elapsedSeconds);
    }

    private void drawHalfFloodedHouse(
            GraphicsContext gc,
            int topRow,
            int leftCol,
            int widthCols,
            int heightRows,
            int variant,
            double offsetX,
            double offsetY,
            double tileSize,
            double elapsedSeconds
    ) {
        double x = offsetX + leftCol * tileSize;
        double y = offsetY + topRow * tileSize;
        double w = widthCols * tileSize;
        double totalH = heightRows * tileSize;
        double p = Math.max(2, Math.floor(tileSize / 16.0));

        Color roofDark;
        Color roofMain;
        Color roofHighlight;
        switch (variant % 3) {
            case 1 -> {
                roofDark = Color.web("#7B2E28");
                roofMain = Color.web("#A84239");
                roofHighlight = Color.web("#D46A5E");
            }
            case 2 -> {
                roofDark = Color.web("#2F5238");
                roofMain = Color.web("#487553");
                roofHighlight = Color.web("#6B9E77");
            }
            default -> {
                roofDark = Color.web("#334163");
                roofMain = Color.web("#4A5D8A");
                roofHighlight = Color.web("#6E84B8");
            }
        }

        double roofH = tileSize * 1.08;
        double wallY = y + roofH - p;
        double wallH = totalH - roofH + p;

        gc.setFill(Color.web("#DFD1BC"));
        gc.fillRect(x + p, wallY, w - p * 2, wallH);

        gc.setFill(Color.web("#6B4C35"));
        gc.fillRect(x + p, wallY, p * 1.6, wallH);
        gc.fillRect(x + w - p * 2.6, wallY, p * 1.6, wallH);
        for (int colIdx = 1; colIdx < widthCols; colIdx++) {
            gc.fillRect(x + colIdx * tileSize - p * 0.8, wallY, p * 1.6, wallH);
        }

        double doorW = tileSize * 0.34;
        double doorH = wallH * 0.72;
        double doorX = x + (w - doorW) / 2.0;
        double doorY = wallY + wallH - doorH;
        gc.setFill(Color.web("#52341D"));
        gc.fillRect(doorX - p * 0.6, doorY - p * 0.6, doorW + p * 1.2, doorH + p * 0.6);
        gc.setFill(Color.web("#875935"));
        gc.fillRect(doorX, doorY, doorW, doorH);
        gc.setFill(Color.web("#F5D76E"));
        gc.fillRect(doorX + doorW - p * 1.5, doorY + doorH * 0.45, p, p);

        for (int colIdx = 0; colIdx < widthCols; colIdx++) {
            double winX = x + colIdx * tileSize + tileSize * 0.22;
            double winY = wallY + wallH * 0.14;
            double winW = tileSize * 0.25;
            double winH = wallH * 0.34;
            if (Math.abs((winX + winW / 2.0) - (doorX + doorW / 2.0)) > tileSize * 0.28) {
                gc.setFill(Color.web("#4D3624"));
                gc.fillRect(winX - 1, winY - 1, winW + 2, winH + 2);
                gc.setFill(Color.web("#FCE68A"));
                gc.fillRect(winX, winY, winW, winH);
                gc.setFill(Color.web("#7A5A3E"));
                gc.fillRect(winX + winW / 2.0 - 0.5, winY, 1, winH);
                gc.fillRect(winX, winY + winH / 2.0 - 0.5, winW, 1);
                gc.setFill(Color.web("#5C4028"));
                gc.fillRect(winX - 2, winY + winH, winW + 4, p);
            }
        }

        double floodDepth = wallH * 0.50;
        double floodTopY = wallY + wallH - floodDepth;

        gc.setFill(Color.rgb(22, 92, 160, 0.54));
        gc.fillRect(x, floodTopY, w, floodDepth + p);

        double waveShift = Math.sin(elapsedSeconds * 3.0 + leftCol) * p;
        gc.setFill(WATER_FOAM);
        gc.fillRect(x + p * 0.5, floodTopY, w - p, Math.max(2, p * 0.9));
        gc.fillRect(x + p * 3 + waveShift, floodTopY + p * 2.2, w * 0.34, Math.max(1.5, p * 0.65));
        gc.fillRect(x + w * 0.52 - waveShift, floodTopY + p * 3.2, w * 0.30, Math.max(1.5, p * 0.65));

        gc.setFill(Color.rgb(25, 35, 25, 0.35));
        gc.fillRect(x + p, wallY, w - p * 2, p * 1.5);

        gc.setFill(roofDark);
        gc.fillRect(x, y + p * 2, w, roofH - p * 2);

        gc.setFill(roofMain);
        gc.fillRect(x + p, y + p, w - p * 2, roofH - p * 2.5);

        gc.setFill(roofHighlight);
        gc.fillRect(x + p * 2, y + p * 1.8, w - p * 4, p * 2.2);

        gc.setFill(roofDark);
        for (double sy = y + p * 5; sy < y + roofH - p * 2; sy += p * 2.4) {
            gc.fillRect(x + p, sy, w - p * 2, Math.max(1, p * 0.65));
        }

        gc.setFill(Color.web("#5C4033"));
        gc.fillRect(x + w - p * 5, y - p * 0.5, p * 2.5, p * 3);

        gc.setStroke(Color.web("#2B2623"));
        gc.setLineWidth(1.2);
        gc.strokeRect(x + 0.5, y + p * 1.5, w - 1, roofH - p * 2);
    }

    private void drawEvacuationLandmark(
            GraphicsContext gc,
            GridMap map,
            Rescuer activeRescuer,
            double offsetX,
            double offsetY,
            double tileSize,
            double elapsedSeconds
    ) {
        int minR = Integer.MAX_VALUE;
        int maxR = -1;
        int minC = Integer.MAX_VALUE;
        int maxC = -1;
        for (int r = 0; r < map.getRows(); r++) {
            for (int c = 0; c < map.getCols(); c++) {
                if (map.getTile(r, c).getTerrain() == TerrainType.EVACUATION_CENTER) {
                    minR = Math.min(minR, r);
                    maxR = Math.max(maxR, r);
                    minC = Math.min(minC, c);
                    maxC = Math.max(maxC, c);
                }
            }
        }
        if (maxC < 0) {
            return;
        }
        double x = offsetX + minC * tileSize;
        double y = offsetY + minR * tileSize;
        double w = (maxC - minC + 1) * tileSize;
        double h = (maxR - minR + 1) * tileSize;
        double p = Math.max(2, Math.floor(tileSize / 16.0));

        gc.setFill(Color.web("#9E2A2B"));
        gc.fillRect(x + p, y + p * 0.5, w - p * 2, tileSize * 0.58);
        gc.setFill(Color.web("#D64045"));
        gc.fillRect(x + p * 2, y + p, w - p * 4, tileSize * 0.46);

        gc.setFill(Color.web("#FFFFFF"));
        gc.fillRect(x + w / 2.0 - p * 2.8, y + p * 2.2, p * 5.6, p * 1.8);
        gc.fillRect(x + w / 2.0 - p * 0.9, y + p * 1.2, p * 1.8, p * 3.8);

        gc.setFill(Color.web("#7A5C3E"));
        gc.fillRect(x + p * 2, y + tileSize * 0.62, p * 1.5, h * 0.35);
        gc.fillRect(x + w - p * 3.5, y + tileSize * 0.62, p * 1.5, h * 0.35);

        gc.setFill(Color.web("#1D3557"));
        gc.fillRoundRect(x + p * 2, y + tileSize * 0.66, w - p * 4, p * 3.2, 4, 4);
        gc.setFont(Font.font("Monospace", FontWeight.BOLD, Math.max(8, tileSize * 0.18)));
        gc.setFill(Color.web("#FFD166"));
        gc.fillText("EVAC SAFE", x + p * 3.2, y + tileSize * 0.66 + p * 2.4);

        if (activeRescuer != null && activeRescuer.getEscortedCount() > 0) {
            double floatY = Math.sin(elapsedSeconds * 5.5) * p * 1.5;
            gc.setFill(Color.web("#06D6A0"));
            gc.fillRoundRect(x + p * 2.5, y - p * 4.5 + floatY, w - p * 5, p * 3.5, 6, 6);
            gc.setFill(Color.web("#102027"));
            gc.setFont(Font.font("Monospace", FontWeight.BOLD, Math.max(8, tileSize * 0.17)));
            gc.fillText("DROP HERE", x + p * 3.5, y - p * 2.0 + floatY);
        }
    }

    private void renderObstaclesAndFortifications(
            GraphicsContext gc,
            GridMap map,
            double offsetX,
            double offsetY,
            double tileSize,
            double elapsedSeconds
    ) {
        int rows = map.getRows();
        int cols = map.getCols();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                MapTile tile = map.getTile(r, c);
                double x = offsetX + c * tileSize;
                double y = offsetY + r * tileSize;

                if (tile.getObstacle() != null) {
                    drawObstacleSprite(gc, tile.getObstacle(), x, y, tileSize, elapsedSeconds);
                }

                if (tile.hasParkedBoat()) {
                    drawMooredBoatSprite(gc, x, y, tileSize, elapsedSeconds);
                }
            }
        }
    }

    private boolean hasAdjacentBuilding(GridMap map, int r, int c) {
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                Position p = new Position(r + dr, c + dc);
                if (map.isInBounds(p) && map.getTile(p).getTerrain().isBuilding()) {
                    return true;
                }
            }
        }
        return false;
    }

    private void drawPokemonTree(GraphicsContext gc, double x, double y, double size, boolean autumnTint) {
        double p = Math.max(2, Math.floor(size / 16.0));
        gc.setFill(Color.rgb(20, 35, 20, 0.30));
        gc.fillOval(x + p * 2.5, y + size - p * 4, size - p * 5, p * 3.2);

        gc.setFill(Color.web("#5C3D24"));
        gc.fillRect(x + p * 6.5, y + p * 10, p * 3, p * 4.5);

        Color outline = autumnTint ? Color.web("#6B2D14") : Color.web("#1D4724");
        Color dark = autumnTint ? Color.web("#A84B22") : Color.web("#2E6936");
        Color mid = autumnTint ? Color.web("#D97430") : Color.web("#489145");
        Color light = autumnTint ? Color.web("#F2A649") : Color.web("#6EC259");

        gc.setFill(outline);
        gc.fillOval(x + p * 1.5, y + p * 1.5, size - p * 3, size - p * 4.5);
        gc.setFill(dark);
        gc.fillOval(x + p * 2.2, y + p * 2.2, size - p * 4.4, size - p * 5.4);
        gc.setFill(mid);
        gc.fillOval(x + p * 2.8, y + p * 1.8, size - p * 5.6, size - p * 6.4);
        gc.setFill(light);
        gc.fillOval(x + p * 4.2, y + p * 2.6, size * 0.44, size * 0.32);
    }

    private void drawBushCluster(GraphicsContext gc, double x, double y, double size) {
        double p = Math.max(2, Math.floor(size / 16.0));
        gc.setFill(Color.web("#2B6332"));
        gc.fillOval(x + p * 2, y + p * 6, p * 6, p * 5);
        gc.fillOval(x + p * 7, y + p * 5, p * 7, p * 6);
        gc.setFill(Color.web("#4E9C4B"));
        gc.fillOval(x + p * 3, y + p * 6.5, p * 4.5, p * 3.5);
        gc.fillOval(x + p * 8, y + p * 5.8, p * 5, p * 4);
    }

    private void drawWoodenFence(GraphicsContext gc, double x, double y, double size) {
        double p = Math.max(2, Math.floor(size / 16.0));
        gc.setFill(Color.web("#9E764B"));
        gc.fillRect(x + p * 1.5, y + p * 7, size - p * 3, p * 1.5);
        gc.fillRect(x + p * 1.5, y + p * 10, size - p * 3, p * 1.5);
        gc.setFill(Color.web("#785532"));
        gc.fillRect(x + p * 2.5, y + p * 5, p * 2, p * 8);
        gc.fillRect(x + size - p * 4.5, y + p * 5, p * 2, p * 8);
    }

    private void drawObstacleSprite(
            GraphicsContext gc,
            Obstacle obstacle,
            double x,
            double y,
            double size,
            double elapsedSeconds
    ) {
        double p = Math.max(2, Math.floor(size / 16.0));
        if (obstacle instanceof Debris) {
            gc.setFill(Color.web("#5E3D23"));
            gc.fillRect(x + p * 2, y + p * 6, size - p * 4, p * 3);
            gc.setFill(Color.web("#875934"));
            gc.fillRect(x + p * 3, y + p * 4, p * 4, p * 7);
            gc.setFill(Color.web("#4D7A38"));
            gc.fillOval(x + p * 8, y + p * 4, p * 5, p * 4);
            gc.fillOval(x + p * 2, y + p * 8, p * 4, p * 4);
        } else if (obstacle instanceof DamagedBridge bridge) {
            gc.setFill(Color.web("#5C3D24"));
            gc.fillRect(x, y + p * 2, size, p * 2);
            gc.fillRect(x, y + size - p * 4, size, p * 2);
            if (bridge.isResolved()) {
                gc.setFill(Color.web("#B0824E"));
                gc.fillRect(x + p, y + p * 4, size - p * 2, size - p * 8);
                gc.setStroke(Color.web("#F4A261"));
                gc.setLineWidth(2);
                gc.strokeLine(x, y + p * 3, x + size, y + p * 3);
                gc.strokeLine(x, y + size - p * 3, x + size, y + size - p * 3);
            } else {
                gc.setFill(Color.web("#8C6239"));
                gc.fillRect(x + p, y + p * 4, p * 4, size - p * 8);
                gc.fillRect(x + size - p * 5, y + p * 4, p * 4, size - p * 8);
                gc.setFill(WATER_DEEP);
                gc.fillRect(x + p * 5, y + p * 4, size - p * 10, size - p * 8);
            }
        } else if (obstacle instanceof DeepWater) {
            double swirl = Math.sin(elapsedSeconds * 3.2 + x) * p;
            gc.setStroke(Color.rgb(190, 232, 255, 0.72));
            gc.setLineWidth(1.5);
            gc.strokeArc(x + p * 4 + swirl, y + p * 4, p * 8, p * 6, 20, 140, ArcType.OPEN);
        }
    }

    private void drawMooredBoatSprite(GraphicsContext gc, double x, double y, double size, double elapsedSeconds) {
        double p = Math.max(2, Math.floor(size / 16.0));
        double bob = Math.sin(elapsedSeconds * 3.8 + x * 0.05) * p * 0.9;
        drawDetailedHull(gc, x, y + bob, size, elapsedSeconds);

        gc.setFill(Color.web("#102027"));
        gc.fillRoundRect(x + p * 3, y - p * 2.2 + bob, size - p * 6, p * 3.2, 4, 4);
        gc.setFill(Color.web("#4CC9F0"));
        gc.setFont(Font.font("Monospace", FontWeight.BOLD, Math.max(8, size * 0.18)));
        gc.fillText("BOAT", x + p * 4.2, y + p * 0.2 + bob);
    }

    private void renderEntityLayer(
            GraphicsContext gc,
            GridMap map,
            Rescuer activeRescuer,
            double offsetX,
            double offsetY,
            double tileSize,
            double elapsedSeconds
    ) {
        double bob = Math.sin(elapsedSeconds * 4.5) * Math.max(1.5, tileSize * 0.04);

        for (Resident resident : map.getResidents()) {
            if (resident.isEvacuated() || resident.isRescued()) {
                continue;
            }
            Position pos = resident.getPosition();
            MapTile tile = map.getTile(pos);
            double x = offsetX + pos.getCol() * tileSize;
            double y = offsetY + pos.getRow() * tileSize + bob;
            drawResidentSprite(gc, resident, tile.getTerrain(), x, y, tileSize);
        }

        for (Rescuer rescuer : map.getRescuers()) {
            Position pos = rescuer.getPosition();
            double x = offsetX + pos.getCol() * tileSize;
            double y = offsetY + pos.getRow() * tileSize + (rescuer == activeRescuer ? bob : 0);
            if (rescuer.isInBoat()) {
                drawPilotedRescueBoat(gc, rescuer, rescuer == activeRescuer, x, y, tileSize, elapsedSeconds);
            } else {
                if (map.getTile(pos).isFlooded()) {
                    drawWaterWakeRing(gc, x, y, tileSize, elapsedSeconds);
                }
                drawRescuerSprite(gc, rescuer, rescuer == activeRescuer, x, y, tileSize);
            }
        }
    }

    private void drawWaterWakeRing(GraphicsContext gc, double x, double y, double size, double elapsedSeconds) {
        double p = Math.max(2, Math.floor(size / 16.0));
        double ripple = Math.sin(elapsedSeconds * 4.2 + x) * p * 0.8;
        gc.setStroke(WATER_FOAM);
        gc.setLineWidth(1.4);
        gc.strokeOval(x + p * 3 - ripple * 0.5, y + size - p * 4.2, size - p * 6 + ripple, p * 2.6);
    }

    private void drawDetailedHull(GraphicsContext gc, double x, double y, double size, double elapsedSeconds) {
        double p = Math.max(2, Math.floor(size / 16.0));
        double wake = Math.sin(elapsedSeconds * 5.0) * p;
        gc.setStroke(WATER_FOAM);
        gc.setLineWidth(1.5);
        gc.strokeOval(x + p * 0.8 + wake * 0.5, y + size - p * 3.8, size - p * 1.6, p * 2.8);

        gc.setFill(Color.web("#16324A"));
        gc.fillRoundRect(x + p * 1.2, y + p * 6.5, size - p * 2.4, size - p * 8.2, 12, 12);

        gc.setFill(Color.web("#F77F00"));
        gc.fillRoundRect(x + p * 1.6, y + p * 5.6, size - p * 3.2, size - p * 8.5, 11, 11);

        gc.setFill(Color.web("#FCBF49"));
        gc.fillRoundRect(x + p * 2.6, y + p * 6.1, size - p * 5.2, p * 1.3, 4, 4);

        gc.setFill(Color.web("#334E68"));
        gc.fillRoundRect(x + p * 3.0, y + p * 7.8, size - p * 6.2, size - p * 11.4, 6, 6);

        gc.setFill(Color.web("#1D3557"));
        gc.fillRect(x + p * 0.4, y + p * 8.2, p * 1.6, p * 3.4);

        gc.setFill(Color.web("#FFFFFF"));
        gc.fillOval(x + size - p * 4.6, y + p * 8.0, p * 2.8, p * 2.8);
        gc.setFill(Color.web("#E63946"));
        gc.fillRect(x + size - p * 3.6, y + p * 8.0, p * 0.8, p * 2.8);
    }

    private void drawPilotedRescueBoat(
            GraphicsContext gc,
            Rescuer rescuer,
            boolean isActive,
            double x,
            double y,
            double size,
            double elapsedSeconds
    ) {
        double p = Math.max(2, Math.floor(size / 16.0));
        if (isActive) {
            gc.setStroke(Color.web("#FFD166"));
            gc.setLineWidth(2.2);
            gc.strokeOval(x + p * 1.0, y + size - p * 4.4, size - p * 2.0, p * 3.6);
        }

        drawDetailedHull(gc, x, y, size, elapsedSeconds);

        gc.setFill(Color.web("#F77F00"));
        gc.fillRect(x + p * 3.2, y + p * 4.5, p * 3.6, p * 3.4);
        gc.setFill(Color.web("#F1C27D"));
        gc.fillRect(x + p * 3.6, y + p * 2.2, p * 2.8, p * 2.4);
        gc.setFill(Color.web("#D62828"));
        gc.fillRect(x + p * 3.3, y + p * 1.4, p * 3.4, p * 1.1);

        int escorted = rescuer.getEscortedCount();
        if (escorted >= 1) {
            gc.setFill(Color.web("#E63946"));
            gc.fillRect(x + p * 7.2, y + p * 4.8, p * 3.2, p * 3.1);
            gc.setFill(Color.web("#F1C27D"));
            gc.fillRect(x + p * 7.5, y + p * 2.6, p * 2.5, p * 2.2);
        }
        if (escorted >= 2) {
            gc.setFill(Color.web("#06D6A0"));
            gc.fillRect(x + p * 10.6, y + p * 5.0, p * 3.0, p * 2.9);
            gc.setFill(Color.web("#F1C27D"));
            gc.fillRect(x + p * 10.8, y + p * 2.9, p * 2.4, p * 2.1);
        }

        gc.setFill(Color.rgb(16, 28, 38, 0.88));
        gc.fillRoundRect(x + p * 1.8, y - p * 2.6, size - p * 3.6, p * 3.4, 4, 4);
        gc.setFont(Font.font("Monospace", FontWeight.BOLD, Math.max(8, size * 0.19)));
        gc.setFill(Color.web("#06D6A0"));
        gc.fillText(rescuer.getId() + " [" + escorted + "/2]", x + p * 2.6, y + p * 0.1);
    }

    private void drawRescuerSprite(
            GraphicsContext gc,
            Rescuer rescuer,
            boolean isActive,
            double x,
            double y,
            double size
    ) {
        double p = Math.max(2, Math.floor(size / 16.0));

        if (isActive) {
            gc.setStroke(Color.web("#FFD166"));
            gc.setLineWidth(2.2);
            gc.strokeOval(x + p * 2, y + size - p * 4.5, size - p * 4, p * 3.5);
        }

        if (rescuer.getEscortedCount() > 0) {
            double followerX = x - p * 3.2;
            double followerY = y + p * 1.2;
            gc.setFill(Color.web("#4EA8DE"));
            gc.fillRect(followerX + p * 5, followerY + p * 6, p * 5, p * 4.5);
            gc.setFill(Color.web("#F1C27D"));
            gc.fillRect(followerX + p * 5.5, followerY + p * 3.2, p * 4, p * 2.8);
        }

        gc.setFill(Color.web("#1D3557"));
        gc.fillRect(x + p * 5.5, y + p * 10.5, p * 2, p * 3.5);
        gc.fillRect(x + p * 8.5, y + p * 10.5, p * 2, p * 3.5);

        gc.setFill(Color.web("#F77F00"));
        gc.fillRect(x + p * 4.5, y + p * 5.5, p * 7, p * 5.5);
        gc.setFill(Color.web("#FCBF49"));
        gc.fillRect(x + p * 5.5, y + p * 6.5, p * 5, p * 1.4);

        gc.setFill(Color.web("#F1C27D"));
        gc.fillRect(x + p * 5.5, y + p * 2.5, p * 5, p * 3.2);

        gc.setFill(Color.web("#D62828"));
        gc.fillRect(x + p * 5, y + p * 1.5, p * 6, p * 1.6);

        gc.setFill(Color.rgb(16, 28, 38, 0.85));
        gc.fillRoundRect(x + p * 2.5, y - p * 2.4, p * 11, p * 3.4, 4, 4);
        gc.setFont(Font.font("Monospace", FontWeight.BOLD, Math.max(9, size * 0.21)));
        gc.setFill(Color.web("#FFD166"));
        String badge = rescuer.getId() + (rescuer.getEscortedCount() > 0 ? "+" + rescuer.getEscortedCount() : "");
        gc.fillText(badge, x + p * 3.5, y + p * 0.2);
    }

    private void drawResidentSprite(GraphicsContext gc, Resident resident, TerrainType terrain, double x, double y, double size) {
        double p = Math.max(2, Math.floor(size / 16.0));
        double yShift = 0;
        if (resident.isOnRooftop()) {
            yShift = (terrain == TerrainType.HOUSE_ROOF) ? -size * 0.14 : -size * 0.56;
        }

        if (resident.isOnRooftop()) {
            gc.setFill(Color.web("#6B4C35"));
            gc.fillRect(x + p * 3, y + p * 12 + yShift, size - p * 6, p * 2.2);
        } else {
            gc.setStroke(WATER_FOAM);
            gc.setLineWidth(1.3);
            gc.strokeOval(x + p * 3.5, y + size - p * 4, size - p * 7, p * 2.4);
        }

        gc.setFill(Color.web("#3D5A80"));
        gc.fillRect(x + p * 6, y + p * 10.5 + yShift, p * 4, p * 3);

        gc.setFill(resident.isOnRooftop() ? Color.web("#E63946") : Color.web("#4EA8DE"));
        gc.fillRect(x + p * 5, y + p * 6 + yShift, p * 6, p * 4.8);

        gc.setFill(Color.web("#F1C27D"));
        gc.fillRect(x + p * 5.8, y + p * 3 + yShift, p * 4.4, p * 3);

        gc.setFill(Color.web("#2B2D42"));
        gc.fillRect(x + p * 5.5, y + p * 2.2 + yShift, p * 5, p * 1.3);

        gc.setFill(Color.web("#FFD166"));
        gc.fillRoundRect(x + p * 3.5, y - p * 2.8 + yShift, p * 9, p * 3.6, 4, 4);
        gc.setFill(Color.web("#1D3557"));
        gc.setFont(Font.font("Monospace", FontWeight.BOLD, Math.max(8, size * 0.19)));
        gc.fillText(resident.isOnRooftop() ? "ROOF!" : "HELP", x + p * 4.3, y - p * 0.1 + yShift);
    }

    private void renderInteractionLayer(
            GraphicsContext gc,
            GridMap map,
            Position hoveredTile,
            Set<Position> highlightedTargets,
            String pendingToolId,
            boolean showGridOverlay,
            double offsetX,
            double offsetY,
            double tileSize,
            double elapsedSeconds
    ) {
        int rows = map.getRows();
        int cols = map.getCols();
        double pulse = 0.28 + 0.14 * Math.sin(elapsedSeconds * 5.0);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Position pos = new Position(r, c);
                MapTile tile = map.getTile(pos);
                double x = offsetX + c * tileSize;
                double y = offsetY + r * tileSize;

                if (showGridOverlay) {
                    gc.setStroke(Color.rgb(255, 255, 255, 0.14));
                    gc.setLineWidth(1);
                    gc.strokeRect(x, y, tileSize, tileSize);
                }

                if (tile.isFloodWarning()) {
                    gc.setFill(Color.rgb(244, 162, 97, pulse));
                    gc.fillRect(x + 2, y + 2, tileSize - 4, tileSize - 4);
                    gc.setStroke(Color.web("#F77F00"));
                    gc.setLineWidth(1.8);
                    gc.strokeRect(x + 2, y + 2, tileSize - 4, tileSize - 4);
                }

                if (highlightedTargets.contains(pos)) {
                    Color targetColor = pendingToolId != null ? Color.web("#06D6A0") : Color.web("#FFD166");
                    gc.setFill(Color.color(targetColor.getRed(), targetColor.getGreen(), targetColor.getBlue(), pulse));
                    gc.fillRect(x + 2, y + 2, tileSize - 4, tileSize - 4);
                    gc.setStroke(targetColor);
                    gc.setLineWidth(2.2);
                    gc.strokeRect(x + 2, y + 2, tileSize - 4, tileSize - 4);
                }

                if (pos.equals(hoveredTile)) {
                    gc.setStroke(Color.WHITE);
                    gc.setLineWidth(2.4);
                    gc.strokeRect(x + 1.5, y + 1.5, tileSize - 3, tileSize - 3);
                }
            }
        }
    }

    private void renderRainfallOverlay(GraphicsContext gc, double width, double height, double elapsedSeconds) {
        gc.setStroke(Color.rgb(215, 238, 255, 0.34));
        gc.setLineWidth(1.2);
        int dropCount = 95;
        for (int i = 0; i < dropCount; i++) {
            double rx = ((i * 137.5 + elapsedSeconds * 190) % (width + 60)) - 30;
            double ry = ((i * 89.3 + elapsedSeconds * 540) % (height + 60)) - 30;
            gc.strokeLine(rx, ry, rx - 6, ry + 14);
        }
    }

    public Position screenToGrid(GridMap map, double canvasWidth, double canvasHeight, double mouseX, double mouseY) {
        int rows = map.getRows();
        int cols = map.getCols();
        double tileSize = Math.floor(Math.min(canvasWidth / cols, canvasHeight / rows));
        double offsetX = Math.floor((canvasWidth - tileSize * cols) / 2.0);
        double offsetY = Math.floor((canvasHeight - tileSize * rows) / 2.0);

        int col = (int) Math.floor((mouseX - offsetX) / tileSize);
        int row = (int) Math.floor((mouseY - offsetY) / tileSize);
        Position pos = new Position(row, col);
        return map.isInBounds(pos) ? pos : null;
    }
}
