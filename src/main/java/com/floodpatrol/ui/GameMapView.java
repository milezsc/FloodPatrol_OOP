package com.floodpatrol.ui;

import com.floodpatrol.game.ActionResult;
import com.floodpatrol.game.GameController;
import com.floodpatrol.model.Direction;
import com.floodpatrol.model.GridMap;
import com.floodpatrol.model.MapTile;
import com.floodpatrol.model.Position;
import com.floodpatrol.model.Rescuer;
import com.floodpatrol.model.Resident;
import com.floodpatrol.model.TerrainType;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public class GameMapView extends StackPane {
    private final GameController controller;
    private final SoundManager soundManager;
    private final PixelArtRenderer renderer;
    private final Canvas canvas;
    private final Runnable onStateChanged;
    private final Consumer<String> onInspectMessage;

    private Position hoveredTile;
    private String pendingToolId;
    private boolean showGridOverlay;
    private boolean showRain;
    private long startNanoTime;

    public GameMapView(
            GameController controller,
            SoundManager soundManager,
            Runnable onStateChanged,
            Consumer<String> onInspectMessage
    ) {
        this.controller = controller;
        this.soundManager = soundManager;
        this.renderer = new PixelArtRenderer();
        this.canvas = new Canvas(760, 520);
        this.onStateChanged = onStateChanged;
        this.onInspectMessage = onInspectMessage;
        this.showGridOverlay = false;
        this.showRain = true;
        this.startNanoTime = System.nanoTime();

        getChildren().add(canvas);
        setMinSize(320, 240);
        setStyle("-fx-background-color: #1D3B31; -fx-border-color: #3D6B59; -fx-border-width: 2;");

        widthProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.doubleValue() > 20) {
                canvas.setWidth(newVal.doubleValue() - 4);
            }
        });
        heightProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.doubleValue() > 20) {
                canvas.setHeight(newVal.doubleValue() - 4);
            }
        });

        canvas.setOnMouseMoved(e -> {
            hoveredTile = renderer.screenToGrid(
                    controller.getMap(),
                    canvas.getWidth(),
                    canvas.getHeight(),
                    e.getX(),
                    e.getY()
            );
            if (hoveredTile != null) {
                onInspectMessage.accept(describeTile(hoveredTile));
            }
        });

        canvas.setOnMouseClicked(e -> {
            Position clicked = renderer.screenToGrid(
                    controller.getMap(),
                    canvas.getWidth(),
                    canvas.getHeight(),
                    e.getX(),
                    e.getY()
            );
            if (clicked != null) {
                handleTileClick(clicked);
            }
        });

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double elapsed = (now - startNanoTime) / 1_000_000_000.0;
                renderer.renderMap(
                        canvas.getGraphicsContext2D(),
                        controller.getMap(),
                        controller.getActiveRescuer(),
                        hoveredTile,
                        computeHighlightedTargets(),
                        pendingToolId,
                        showGridOverlay,
                        showRain,
                        elapsed
                );
            }
        };
        timer.start();
    }

    private void handleTileClick(Position clicked) {
        if (pendingToolId != null) {
            ActionResult result = controller.deployEquipment(pendingToolId, clicked);
            if (result.isSuccess()) {
                soundManager.playEquipmentDeploy();
                pendingToolId = null;
            } else {
                soundManager.playError();
            }
            onStateChanged.run();
            return;
        }

        MapTile tile = controller.getMap().getTile(clicked);
        Position activePos = controller.getActiveRescuer().getPosition();

        if (activePos.manhattanDistance(clicked) == 1 && hasRooftopResident(tile)) {
            ActionResult ladderRes = controller.deployEquipment("LADDER", clicked);
            if (ladderRes.isSuccess()) {
                soundManager.playRescueSuccess();
            } else {
                soundManager.playError();
            }
            onStateChanged.run();
            return;
        }

        Direction stepDir = directionBetween(activePos, clicked);
        if (stepDir != null) {
            ActionResult result = controller.moveActiveRescuer(stepDir);
            if (result.isSuccess()) {
                if (result.getMessage().contains("evacuated")) {
                    soundManager.playRescueSuccess();
                } else {
                    soundManager.playMoveStep();
                }
            } else {
                soundManager.playError();
            }
            onStateChanged.run();
        } else {
            onInspectMessage.accept(describeTile(clicked));
        }
    }

    private boolean hasRooftopResident(MapTile tile) {
        for (Resident r : tile.getResidents()) {
            if (r.isAwaitingRescue() && r.isOnRooftop()) {
                return true;
            }
        }
        return false;
    }

    private Direction directionBetween(Position from, Position to) {
        int dr = to.getRow() - from.getRow();
        int dc = to.getCol() - from.getCol();
        if (dr == -1 && dc == 0) return Direction.UP;
        if (dr == 1 && dc == 0) return Direction.DOWN;
        if (dr == 0 && dc == -1) return Direction.LEFT;
        if (dr == 0 && dc == 1) return Direction.RIGHT;
        return null;
    }

    private Set<Position> computeHighlightedTargets() {
        Set<Position> targets = new HashSet<>();
        GridMap map = controller.getMap();
        Rescuer active = controller.getActiveRescuer();
        Position pos = active.getPosition();

        if (pendingToolId != null) {
            if ("BOAT".equals(pendingToolId)) {
                targets.add(pos);
            }
            for (Direction dir : Direction.values()) {
                Position adj = pos.step(dir);
                if (map.isInBounds(adj)) {
                    targets.add(adj);
                }
            }
            return targets;
        }

        for (Direction dir : Direction.values()) {
            Position adj = pos.step(dir);
            if (!map.isInBounds(adj)) {
                continue;
            }
            MapTile tile = map.getTile(adj);
            if (hasRooftopResident(tile) && active.canEscortMore()) {
                targets.add(adj);
            } else if (active.isInBoat()) {
                if (tile.canEnterByBoat() || tile.canEnterOnFoot()) {
                    targets.add(adj);
                }
            } else if (tile.canEnterOnFoot()) {
                targets.add(adj);
            }
        }
        return targets;
    }

    private String describeTile(Position pos) {
        MapTile tile = controller.getMap().getTile(pos);
        StringBuilder sb = new StringBuilder();
        sb.append("Tile ").append(pos).append(" | ");
        if (tile.getTerrain() == TerrainType.GRASS) {
            sb.append("FLOODED YARD (Impassable - Stay on Streets)");
        } else {
            sb.append(tile.getTerrain().name());
            if (tile.isSurgeFlooded()) {
                sb.append(" | FLASH SURGE");
            } else if (tile.isFlooded()) {
                sb.append(" | FLOODED STREET");
            }
        }
        if (tile.hasParkedBoat()) {
            sb.append(" | MOORED RESCUE BOAT (Step onto tile to board)");
        }
        if (tile.getObstacle() != null) {
            sb.append(" | Obstacle: ").append(tile.getObstacle().getName());
        }
        for (Resident r : tile.getResidents()) {
            if (!r.isEvacuated()) {
                sb.append(" | Victim: ").append(r.getName())
                        .append(r.isOnRooftop() ? " (On Rooftop - Pull alongside & click to extract)" : " (Escorted)");
            }
        }
        return sb.toString();
    }

    public void setPendingToolId(String toolId) {
        this.pendingToolId = toolId;
    }

    public String getPendingToolId() {
        return pendingToolId;
    }

    public void cancelPendingTool() {
        this.pendingToolId = null;
    }

    public void setShowGridOverlay(boolean showGridOverlay) {
        this.showGridOverlay = showGridOverlay;
    }

    public boolean isShowGridOverlay() {
        return showGridOverlay;
    }

    public void setShowRain(boolean showRain) {
        this.showRain = showRain;
    }

    public boolean isShowRain() {
        return showRain;
    }
}
