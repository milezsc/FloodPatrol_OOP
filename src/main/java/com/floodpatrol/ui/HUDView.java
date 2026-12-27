package com.floodpatrol.ui;

import com.floodpatrol.game.GameController;
import com.floodpatrol.model.Rescuer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class HUDView extends HBox {
    private final GameController controller;
    private final Label levelLabel;
    private final Label boatStatusLabel;
    private final Label rescuedLabel;
    private final Label turnsLabel;
    private final Label scoreLabel;
    private final Label dangerValueLabel;
    private final ProgressBar dangerBar;

    public HUDView(GameController controller) {
        this.controller = controller;
        setSpacing(12);
        setPadding(new Insets(8, 14, 8, 14));
        setAlignment(Pos.CENTER_LEFT);
        setStyle("-fx-background-color: #16242F; -fx-border-color: #2E4A62; -fx-border-width: 0 0 2 0;");

        Label logo = new Label("FLOODPATROL");
        logo.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #FFD166;");

        levelLabel = new Label();
        levelLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #E0FBFC;");

        boatStatusLabel = createStatBadge("#F77F00");
        rescuedLabel = createStatBadge("#06D6A0");
        turnsLabel = createStatBadge("#4CC9F0");
        scoreLabel = createStatBadge("#FFD166");

        dangerValueLabel = new Label("Danger: 0%");
        dangerValueLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B;");

        dangerBar = new ProgressBar(0);
        dangerBar.setPrefWidth(130);
        dangerBar.setPrefHeight(13);

        VBox dangerBox = new VBox(2, dangerValueLabel, dangerBar);
        dangerBox.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        getChildren().addAll(logo, levelLabel, spacer, boatStatusLabel, rescuedLabel, turnsLabel, scoreLabel, dangerBox);
        refresh();
    }

    private Label createStatBadge(String accentHex) {
        Label label = new Label();
        label.setStyle(
                "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";"
                        + "-fx-background-color: #1E3242; -fx-padding: 4 10 4 10; -fx-background-radius: 6;"
        );
        return label;
    }

    public void refresh() {
        levelLabel.setText(controller.getCurrentLevel().getName());
        Rescuer active = controller.getActiveRescuer();
        if (active.isInBoat()) {
            boatStatusLabel.setText("Boat: Piloting (" + active.getEscortedCount() + "/2)");
        } else {
            boatStatusLabel.setText("Boat: Moored at Dock");
        }

        int rescued = controller.getMap().getEvacuatedCount();
        int target = controller.getCurrentLevel().getRequiredRescues();
        rescuedLabel.setText("Evacuated: " + rescued + " / " + target);
        turnsLabel.setText("Turns: " + controller.getRemainingTurns());
        scoreLabel.setText("Score: " + controller.getScoreManager().getTotalCampaignScore());

        int danger = controller.getFloodSystem().getDangerMeter();
        dangerValueLabel.setText("Danger: " + danger + "%");
        dangerBar.setProgress(danger / 100.0);
        if (danger >= 75) {
            dangerBar.setStyle("-fx-accent: #EF233C;");
        } else if (danger >= 45) {
            dangerBar.setStyle("-fx-accent: #F77F00;");
        } else {
            dangerBar.setStyle("-fx-accent: #06D6A0;");
        }
    }
}
