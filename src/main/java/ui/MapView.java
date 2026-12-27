package ui;

import game.GameController;
import java.util.Map;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import model.FloodSystem;
import model.GridMap;
import model.MapTile;
import model.Obstacle;
import model.Rescuer;
import model.Resident;
import model.TileState;

/**
 * Draws the map on a Canvas. It only reads the model and never changes it.
 * Mouse clicks and hovers are passed to handlers, and GameScreen decides what they mean.
 */
public final class MapView extends Canvas {
    /** Receives the tile coordinates of a mouse event. */
    public interface TileHandler {
        void onTile(int x, int y);
    }

    private static final double CELL = 64;
    private static final Color GROUND = Color.web("#d9c89a");
    private static final Color SAFE = Color.web("#5fae5a");
    private static final Color WATER = Color.web("#3d8fd1");
    private static final Color WATER_LINE = Color.web("#a9d4f5");
    private static final Color DEEP = Color.web("#14385c");
    private static final Color GRID = Color.rgb(0, 0, 0, 0.18);
    private static final Color WALL = Color.web("#8e9aa3");
    private static final Color ROOF = Color.web("#b8473a");
    private static final Color WINDOW = Color.web("#f2e9b8");
    private static final Color WOOD = Color.web("#7b5233");
    private static final Color WOOD_LIGHT = Color.web("#a8743f");
    private static final Color SANDBAG = Color.web("#c9a96a");
    private static final Color ELEVATION_TEXT = Color.rgb(60, 50, 30, 0.7);
    private static final Color WARNING = Color.web("#f39c12");
    private static final Color ADULT_SHIRT = Color.web("#8e44ad");
    private static final Color HAIR = Color.web("#d5dbdf");
    /** Picture data only: the shirt colour for each kind of person. */
    private static final Map<String, Color> SHIRTS = Map.of(
            "Child", Color.web("#f4b400"), "Adult", ADULT_SHIRT, "Senior citizen", Color.web("#16a085"));
    private static final Color RESCUER = Color.web("#e67e22");
    private static final Color ACTIVE_RING = Color.web("#ffe066");
    private static final Color OUTLINE = Color.web("#2c2c2c");

    private TileHandler clickHandler = (x, y) -> { };
    private TileHandler hoverHandler = (x, y) -> { };
    private GameController lastController;
    private int lastActiveRescuer;
    private int hoverX = -1;
    private int hoverY = -1;

    public MapView() {
        setOnMouseClicked(event -> {
            int x = tileIndex(event.getX());
            int y = tileIndex(event.getY());
            if (isInsideMap(x, y)) {
                clickHandler.onTile(x, y);
            }
        });
        setOnMouseMoved(event -> {
            int x = tileIndex(event.getX());
            int y = tileIndex(event.getY());
            if (!isInsideMap(x, y)) {
                x = -1;
                y = -1;
            }
            if (x != hoverX || y != hoverY) {
                hoverX = x;
                hoverY = y;
                hoverHandler.onTile(x, y);
                redraw();
            }
        });
        setOnMouseExited(event -> {
            hoverX = -1;
            hoverY = -1;
            hoverHandler.onTile(-1, -1);
            redraw();
        });
    }

    public void setClickHandler(TileHandler handler) {
        this.clickHandler = handler;
    }

    public void setHoverHandler(TileHandler handler) {
        this.hoverHandler = handler;
    }

    /** Draws the whole map for the current state of the game. */
    public void draw(GameController controller, int activeRescuer) {
        this.lastController = controller;
        this.lastActiveRescuer = activeRescuer;
        GridMap map = controller.getMap();
        double width = map.getWidth() * CELL;
        double height = map.getHeight() * CELL;
        if (getWidth() != width || getHeight() != height) {
            setWidth(width);
            setHeight(height);
        }
        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, width, height);
        FloodSystem flood = controller.getFloodSystem();

        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                drawTile(gc, map.getTile(x, y), x * CELL, y * CELL, flood);
            }
        }
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                MapTile tile = map.getTile(x, y);
                drawObstacle(gc, tile.getObstacle(), x * CELL, y * CELL);
                drawWaitingResident(gc, controller, tile, x * CELL, y * CELL);
            }
        }
        for (int i = 0; i < map.getRescuers().size(); i++) {
            drawRescuer(gc, map.getRescuers().get(i), i == activeRescuer);
        }
        if (isInsideMap(hoverX, hoverY)) {
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(3);
            gc.strokeRect(hoverX * CELL + 1.5, hoverY * CELL + 1.5, CELL - 3, CELL - 3);
        }
    }

    private void redraw() {
        if (lastController != null) {
            draw(lastController, lastActiveRescuer);
        }
    }

    private int tileIndex(double pixel) {
        return (int) Math.floor(pixel / CELL);
    }

    private boolean isInsideMap(int x, int y) {
        return lastController != null && lastController.getMap().isInside(x, y);
    }

    // ---- tiles ----

    private void drawTile(GraphicsContext gc, MapTile tile, double px, double py, FloodSystem flood) {
        TileState terrain = tile.getTerrain();
        if (tile.isSafeZone()) {
            gc.setFill(SAFE);
            gc.fillRect(px, py, CELL, CELL);
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(3);
            gc.strokeLine(px + CELL / 2 - 8, py + CELL / 2, px + CELL / 2 + 8, py + CELL / 2);
            gc.strokeLine(px + CELL / 2, py + CELL / 2 - 8, px + CELL / 2, py + CELL / 2 + 8);
        } else if (terrain == TileState.FLOODED) {
            drawWater(gc, px, py, WATER);
        } else if (terrain == TileState.BLOCKED) {
            drawBuilding(gc, px, py);
        } else {
            int height = Math.max(0, Math.min(9, tile.getElevation()));
            gc.setFill(GROUND.deriveColor(0, 1, 0.78 + height * 0.025, 1));
            gc.fillRect(px, py, CELL, CELL);
            drawText(gc, String.valueOf(tile.getElevation()), px + 9, py + 10, 11, ELEVATION_TEXT);
        }
        gc.setStroke(GRID);
        gc.setLineWidth(1);
        gc.strokeRect(px, py, CELL, CELL);

        if (tile.isProtected()) {
            drawSandbags(gc, px, py);
        }
        boolean floodsNext = terrain == TileState.SAFE && !tile.isSafeZone() && !tile.isProtected()
                && tile.getElevation() == flood.getWaterLevel() && flood.getTurnsUntilNextRise() == 1;
        if (floodsNext) {
            gc.setStroke(WARNING);
            gc.setLineWidth(3);
            gc.strokeRect(px + 3, py + 3, CELL - 6, CELL - 6);
        }
    }

    private void drawWater(GraphicsContext gc, double px, double py, Color color) {
        gc.setFill(color);
        gc.fillRect(px, py, CELL, CELL);
        gc.setStroke(WATER_LINE);
        gc.setLineWidth(2);
        for (int row = 0; row < 3; row++) {
            double y = py + 14 + row * 18;
            gc.strokePolyline(
                    new double[] {px + 6, px + 18, px + 30, px + 42, px + 54},
                    new double[] {y, y - 4, y, y - 4, y},
                    5);
        }
    }

    private void drawBuilding(GraphicsContext gc, double px, double py) {
        gc.setFill(GROUND.deriveColor(0, 1, 0.8, 1));
        gc.fillRect(px, py, CELL, CELL);
        gc.setFill(WALL);
        gc.fillRect(px + 8, py + 28, CELL - 16, CELL - 34);
        gc.setFill(ROOF);
        gc.fillPolygon(new double[] {px + 3, px + CELL / 2, px + CELL - 3}, new double[] {py + 30, py + 6, py + 30}, 3);
        gc.setFill(WINDOW);
        gc.fillRect(px + CELL / 2 - 5, py + 38, 10, 10);
    }

    private void drawSandbags(GraphicsContext gc, double px, double py) {
        gc.setFill(SANDBAG);
        gc.setStroke(WOOD);
        gc.setLineWidth(1.5);
        double[][] bags = {{6, 44}, {24, 44}, {42, 44}, {15, 33}, {33, 33}};
        for (double[] bag : bags) {
            gc.fillRoundRect(px + bag[0], py + bag[1], 17, 11, 7, 7);
            gc.strokeRoundRect(px + bag[0], py + bag[1], 17, 11, 7, 7);
        }
    }

    // ---- obstacles ----

    private void drawObstacle(GraphicsContext gc, Obstacle obstacle, double px, double py) {
        if (obstacle == null) {
            return;
        }
        switch (obstacle.getName()) {
            case "Debris" -> {
                if (!obstacle.isResolved()) {
                    drawDebris(gc, px, py);
                }
            }
            case "Deep water" -> {
                if (!obstacle.isResolved()) {
                    drawWater(gc, px, py, DEEP);
                }
            }
            case "Damaged bridge" -> drawBridge(gc, px, py, obstacle.isResolved());
            default -> drawText(gc, "?", px + CELL / 2, py + CELL / 2, 20, Color.BLACK);
        }
    }

    private void drawDebris(GraphicsContext gc, double px, double py) {
        double cx = px + CELL / 2;
        double cy = py + CELL / 2;
        double[] angles = {-25, 20, 70, -60};
        gc.setStroke(OUTLINE);
        gc.setLineWidth(1);
        for (int i = 0; i < angles.length; i++) {
            gc.save();
            gc.translate(cx + (i - 1.5) * 3, cy + (i % 2 == 0 ? -3 : 4));
            gc.rotate(angles[i]);
            gc.setFill(i % 2 == 0 ? WOOD : WOOD_LIGHT);
            gc.fillRect(-23, -4, 46, 8);
            gc.strokeRect(-23, -4, 46, 8);
            gc.restore();
        }
    }

    private void drawBridge(GraphicsContext gc, double px, double py, boolean repaired) {
        gc.setFill(WATER);
        gc.fillRect(px, py, CELL, CELL);
        gc.setFill(WOOD_LIGHT);
        gc.setStroke(OUTLINE);
        gc.setLineWidth(1);
        if (repaired) {
            gc.fillRect(px, py + 16, CELL, CELL - 32);
            gc.strokeRect(px, py + 16, CELL, CELL - 32);
            gc.setStroke(WOOD);
            gc.setLineWidth(2);
            for (int i = 1; i < 6; i++) {
                gc.strokeLine(px + i * CELL / 6, py + 16, px + i * CELL / 6, py + CELL - 16);
            }
        } else {
            gc.fillRect(px, py + 16, 20, CELL - 32);
            gc.strokeRect(px, py + 16, 20, CELL - 32);
            gc.fillRect(px + CELL - 20, py + 16, 20, CELL - 32);
            gc.strokeRect(px + CELL - 20, py + 16, 20, CELL - 32);
            drawText(gc, "!", px + CELL / 2, py + CELL / 2, 22, ROOF);
        }
    }

    // ---- people ----

    private void drawWaitingResident(GraphicsContext gc, GameController controller, MapTile tile, double px, double py) {
        Resident resident = tile.getResident();
        if (resident == null || resident.isRescued() || resident.isEscorted()) {
            return;
        }
        int number = controller.getMap().getResidents().indexOf(resident) + 1;
        double cx = px + CELL / 2;
        Color labelColor = "Child".equals(resident.getTypeName()) ? OUTLINE : Color.WHITE;
        if (resident.isOnRoof()) {
            drawResident(gc, resident, cx, py + 24, 0.8);
            drawText(gc, kindLetter(resident) + number, cx, py + 20, 10, labelColor);
            drawText(gc, "HELP", cx, py + CELL - 8, 10, Color.WHITE);
        } else {
            drawResident(gc, resident, cx, py + CELL / 2 + 8, 1.0);
            drawText(gc, kindLetter(resident) + number, cx, py + CELL / 2 + 12, 11, labelColor);
        }
    }

    /** C for a child, A for an adult, S for a senior citizen, so the kind can be read on the map. */
    private static String kindLetter(Resident resident) {
        return resident.getTypeName().substring(0, 1);
    }

    /** A child is drawn smaller, and a senior citizen has grey hair and a walking cane. */
    private void drawResident(GraphicsContext gc, Resident resident, double cx, double cy, double scale) {
        String type = resident.getTypeName();
        double size = "Child".equals(type) ? scale * 0.75 : scale;
        drawPerson(gc, cx, cy, size, SHIRTS.getOrDefault(type, ADULT_SHIRT));
        if ("Senior citizen".equals(type)) {
            gc.setFill(HAIR);
            gc.fillOval(cx - 6 * size, cy - 23 * size, 12 * size, 6 * size);
            gc.setStroke(WOOD);
            gc.setLineWidth(2);
            gc.strokeLine(cx + 11 * size, cy - 3 * size, cx + 11 * size, cy + 12 * size);
        }
    }

    private void drawRescuer(GraphicsContext gc, Rescuer rescuer, boolean active) {
        MapTile at = rescuer.getPosition();
        double px = at.getX() * CELL;
        double py = at.getY() * CELL;
        double cx = px + CELL / 2;
        double cy = py + CELL / 2;
        if (rescuer.isOnBoat()) {
            gc.setFill(WOOD);
            gc.setStroke(OUTLINE);
            gc.setLineWidth(1.5);
            double[] xs = {cx - 27, cx + 27, cx + 18, cx - 18};
            double[] ys = {cy + 8, cy + 8, cy + 24, cy + 24};
            gc.fillPolygon(xs, ys, 4);
            gc.strokePolygon(xs, ys, 4);
        }
        if (active) {
            gc.setStroke(ACTIVE_RING);
            gc.setLineWidth(4);
            gc.strokeOval(cx - 23, cy - 23, 46, 46);
        }
        gc.setFill(RESCUER);
        gc.fillOval(cx - 18, cy - 18, 36, 36);
        gc.setStroke(OUTLINE);
        gc.setLineWidth(2);
        gc.strokeOval(cx - 18, cy - 18, 36, 36);
        drawText(gc, rescuer.getName(), cx, cy, 14, Color.WHITE);

        for (int i = 0; i < rescuer.getEscorted().size(); i++) {
            drawResident(gc, rescuer.getEscorted().get(i), px + CELL - 11 - i * 13, py + 26, 0.55);
        }
    }

    private void drawPerson(GraphicsContext gc, double cx, double cy, double scale, Color color) {
        gc.setFill(color);
        gc.setStroke(OUTLINE);
        gc.setLineWidth(1);
        gc.fillOval(cx - 6 * scale, cy - 22 * scale, 12 * scale, 12 * scale);
        gc.strokeOval(cx - 6 * scale, cy - 22 * scale, 12 * scale, 12 * scale);
        gc.fillRoundRect(cx - 8 * scale, cy - 9 * scale, 16 * scale, 20 * scale, 8 * scale, 8 * scale);
        gc.strokeRoundRect(cx - 8 * scale, cy - 9 * scale, 16 * scale, 20 * scale, 8 * scale, 8 * scale);
    }

    private void drawText(GraphicsContext gc, String text, double cx, double cy, double size, Color color) {
        gc.setFont(Font.font("System", FontWeight.BOLD, size));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.setFill(color);
        gc.fillText(text, cx, cy);
    }
}
