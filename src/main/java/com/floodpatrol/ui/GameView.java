package com.floodpatrol.ui;

import com.floodpatrol.game.ActionResult;
import com.floodpatrol.game.GameController;
import com.floodpatrol.game.MissionStatus;
import com.floodpatrol.model.Direction;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class GameView extends BorderPane {
    private final GameController controller;
    private final SoundManager soundManager;
    private final HUDView hudView;
    private final GameMapView mapView;
    private final EquipmentPanel equipmentPanel;
    private final Label inspectBanner;
    private final Runnable onMissionEnded;
    private final Runnable onReturnMenu;

    private Button ladderBtn;
    private Button ropeBtn;
    private Button clearBtn;
    private Button cancelToolBtn;
    private Button endTurnBtn;

    public GameView(
            GameController controller,
            SoundManager soundManager,
            Runnable onMissionEnded,
            Runnable onReturnMenu
    ) {
        this.controller = controller;
        this.soundManager = soundManager;
        this.onMissionEnded = onMissionEnded;
        this.onReturnMenu = onReturnMenu;

        setStyle("-fx-background-color: #101C26;");

        this.hudView = new HUDView(controller);
        setTop(hudView);

        this.inspectBanner = new Label("Hover over any tile to inspect flooded streets, moored boats, or rooftop victims.");
        this.inspectBanner.setStyle(
                "-fx-background-color: #16242F; -fx-text-fill: #A8DADC; -fx-padding: 5 12 5 12; -fx-font-size: 11.5px;"
        );
        this.inspectBanner.setMaxWidth(Double.MAX_VALUE);

        this.mapView = new GameMapView(
                controller,
                soundManager,
                this::refreshAll,
                inspectBanner::setText
        );

        VBox centerWrapper = new VBox(mapView, inspectBanner);
        VBox.setVgrow(mapView, Priority.ALWAYS);
        setCenter(centerWrapper);

        this.equipmentPanel = new EquipmentPanel(
                controller,
                this::toggleEquipmentSelection
        );
        setRight(equipmentPanel);

        setBottom(buildBottomActionBar());
        setupKeyboardControls();
        refreshAll();
    }

    private FlowPane buildBottomActionBar() {
        FlowPane bar = new FlowPane(6, 6);
        bar.setPadding(new Insets(8, 12, 8, 12));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color: #16242F; -fx-border-color: #2E4A62; -fx-border-width: 2 0 0 0;");

        ladderBtn = createActionButton("Use Ladder", "Select an adjacent house roof to extract victim (Key: L)");
        ladderBtn.setOnAction(e -> toggleEquipmentSelection("LADDER"));

        ropeBtn = createActionButton("Use Rope", "Select adjacent damaged bridge to secure crossing");
        ropeBtn.setOnAction(e -> toggleEquipmentSelection("ROPE"));

        clearBtn = createActionButton("Clear Debris", "Select adjacent debris obstacle to clear street");
        clearBtn.setOnAction(e -> toggleEquipmentSelection("CLEARING_TOOL"));

        cancelToolBtn = createActionButton("Cancel Tool", "Cancel current equipment targeting (Key: ESC)");
        cancelToolBtn.setOnAction(e -> {
            mapView.cancelPendingTool();
            soundManager.playButtonClick();
            refreshAll();
        });

        endTurnBtn = createActionButton("End Turn", "Wait in place and advance flood conditions (Key: SPACE)");
        endTurnBtn.setOnAction(e -> {
            controller.endTurnWithoutAction();
            soundManager.playMoveStep();
            refreshAll();
        });

        Button menuBtn = createActionButton("Menu", "Return to Main Menu");
        menuBtn.setOnAction(e -> {
            soundManager.playButtonClick();
            onReturnMenu.run();
        });

        bar.getChildren().addAll(
                ladderBtn, ropeBtn, clearBtn,
                cancelToolBtn, endTurnBtn, menuBtn
        );
        return bar;
    }

    private Button createActionButton(String text, String tooltipText) {
        Button btn = new Button(text);
        btn.setTooltip(new Tooltip(tooltipText));
        btn.setStyle("-fx-background-color: #264653; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 11.5px; -fx-padding: 6 10 6 10;");
        return btn;
    }

    private void toggleEquipmentSelection(String toolId) {
        if (!controller.getInventory().hasAvailable(toolId)) {
            soundManager.playError();
            return;
        }
        if (toolId.equals(mapView.getPendingToolId())) {
            mapView.cancelPendingTool();
        } else {
            mapView.setPendingToolId(toolId);
            inspectBanner.setText("Targeting mode active for " + toolId + ". Click a highlighted tile or press ESC to cancel.");
        }
        soundManager.playButtonClick();
        refreshAll();
    }

    private void setupKeyboardControls() {
        setFocusTraversable(true);
        setOnKeyPressed(e -> {
            KeyCode code = e.getCode();
            if (code == KeyCode.L) {
                toggleEquipmentSelection("LADDER");
            } else if (code == KeyCode.ESCAPE) {
                mapView.cancelPendingTool();
                refreshAll();
            } else if (code == KeyCode.UP || code == KeyCode.W) {
                performDirectionalMove(Direction.UP);
            } else if (code == KeyCode.DOWN || code == KeyCode.S) {
                performDirectionalMove(Direction.DOWN);
            } else if (code == KeyCode.LEFT || code == KeyCode.A) {
                performDirectionalMove(Direction.LEFT);
            } else if (code == KeyCode.RIGHT || code == KeyCode.D) {
                performDirectionalMove(Direction.RIGHT);
            } else if (code == KeyCode.SPACE) {
                controller.endTurnWithoutAction();
                refreshAll();
            }
        });
    }

    private void performDirectionalMove(Direction dir) {
        mapView.cancelPendingTool();
        ActionResult res = controller.moveActiveRescuer(dir);
        if (res.isSuccess()) {
            if (res.getMessage().contains("evacuated")) {
                soundManager.playRescueSuccess();
            } else {
                soundManager.playMoveStep();
            }
        } else {
            soundManager.playError();
        }
        refreshAll();
    }

    public void refreshAll() {
        hudView.refresh();
        equipmentPanel.refresh(mapView.getPendingToolId());

        ladderBtn.setDisable(!controller.getActiveRescuer().canEscortMore());
        updateToolButton(ropeBtn, "ROPE", "No Rescue Ropes left in inventory");
        updateToolButton(clearBtn, "CLEARING_TOOL", "No Clearing Tools left in inventory");

        cancelToolBtn.setDisable(mapView.getPendingToolId() == null);

        if (controller.getMissionStatus() != MissionStatus.IN_PROGRESS) {
            if (controller.getMissionStatus() == MissionStatus.VICTORY) {
                soundManager.playMissionVictory();
            } else {
                soundManager.playMissionFailure();
            }
            onMissionEnded.run();
        }
    }

    private void updateToolButton(Button btn, String toolId, String disabledReason) {
        boolean available = controller.getInventory().hasAvailable(toolId);
        btn.setDisable(!available);
        if (!available) {
            btn.setTooltip(new Tooltip(disabledReason));
        }
    }

    public GameMapView getMapView() {
        return mapView;
    }
}
