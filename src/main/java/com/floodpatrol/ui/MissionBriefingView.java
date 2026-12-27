package com.floodpatrol.ui;

import com.floodpatrol.model.Inventory;
import com.floodpatrol.model.Level;
import com.floodpatrol.model.RescueEquipment;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MissionBriefingView extends StackPane {
    public MissionBriefingView(
            Level level,
            SoundManager soundManager,
            Runnable onStartMission,
            Runnable onBackToMenu
    ) {
        setStyle("-fx-background-color: #101C26;");

        VBox panel = new VBox(16);
        panel.setMaxWidth(720);
        panel.setPadding(new Insets(28));
        panel.setStyle(
                "-fx-background-color: #1A2B38; -fx-background-radius: 14;"
                        + "-fx-border-color: #4CC9F0; -fx-border-width: 2; -fx-border-radius: 14;"
        );

        Label header = new Label("MISSION BRIEFING - " + level.getName().toUpperCase());
        header.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #FFD166;");

        Label diffLabel = new Label("Difficulty: " + level.getDifficulty()
                + "   |   Turn Limit: " + level.getTurnLimit()
                + "   |   Initial Danger: 0% (+" + level.getDangerPerTurn() + "% per turn)");
        diffLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #8ECAE6;");

        Label situation = new Label("Situation:\n" + level.getSituationDescription());
        situation.setWrapText(true);
        situation.setStyle("-fx-font-size: 14px; -fx-text-fill: #F1FAEE;");

        Label objective = new Label("Primary Objective:\n" + level.getObjectiveDescription()
                + " (Total Rooftop Victims: " + level.getMap().getResidents().size() + ")");
        objective.setWrapText(true);
        objective.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #06D6A0;");

        StringBuilder gearText = new StringBuilder("Available Rescue Equipment:\n");
        Inventory inv = level.getInventory();
        for (RescueEquipment eq : inv.getAllEquipment().values()) {
            if ("BOAT".equals(eq.getId())) {
                continue;
            }
            String countLabel = eq.isPermanent() ? "Permanent (Unlimited)" : inv.getQuantity(eq.getId()) + " unit(s)";
            gearText.append(" - ").append(eq.getDisplayName()).append(": ")
                    .append(countLabel).append(" - ")
                    .append(eq.getDescription()).append("\n");
        }
        Label gearLabel = new Label(gearText.toString().trim());
        gearLabel.setWrapText(true);
        gearLabel.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #E0FBFC; -fx-background-color: #12202B; -fx-padding: 12; -fx-background-radius: 8;");

        Button startBtn = new Button("Start Mission");
        startBtn.setStyle("-fx-background-color: #06D6A0; -fx-text-fill: #101C26; -fx-font-size: 15px; -fx-font-weight: bold; -fx-padding: 10 24 10 24; -fx-background-radius: 8;");
        startBtn.setOnAction(e -> {
            soundManager.playButtonClick();
            onStartMission.run();
        });

        Button backBtn = new Button("Back to Menu");
        backBtn.setStyle("-fx-background-color: #264653; -fx-text-fill: #FFFFFF; -fx-font-size: 14px; -fx-padding: 10 18 10 18; -fx-background-radius: 8;");
        backBtn.setOnAction(e -> {
            soundManager.playButtonClick();
            onBackToMenu.run();
        });

        HBox actions = new HBox(14, backBtn, startBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        panel.getChildren().addAll(header, diffLabel, situation, objective, gearLabel, actions);
        getChildren().add(panel);
    }
}
