package com.floodpatrol.ui;

import com.floodpatrol.game.GameController;
import com.floodpatrol.game.MissionStatus;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class ResultView extends StackPane {
    public ResultView(
            GameController controller,
            SoundManager soundManager,
            Runnable onNextLevel,
            Runnable onRetryLevel,
            Runnable onReturnMenu
    ) {
        setStyle("-fx-background-color: #101C26;");

        MissionStatus status = controller.getMissionStatus();
        boolean victory = status == MissionStatus.VICTORY;
        boolean campaignComplete = victory && controller.getCurrentLevel().getLevelNumber() == 3;

        VBox card = new VBox(14);
        card.setMaxWidth(600);
        card.setPadding(new Insets(26));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(
                "-fx-background-color: #1A2B38; -fx-background-radius: 12; -fx-border-width: 2; -fx-border-radius: 12;"
                        + (victory ? "-fx-border-color: #06D6A0;" : "-fx-border-color: #EF233C;")
        );

        String titleText = campaignComplete
                ? "CAMPAIGN COMPLETE - BARANGAY SAVED!"
                : (victory ? "MISSION ACCOMPLISHED" : "MISSION FAILED");
        Label title = new Label(titleText);
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold;"
                        + (victory ? "-fx-text-fill: #06D6A0;" : "-fx-text-fill: #EF233C;")
        );

        Label reason = new Label(controller.getStatusMessage());
        reason.setWrapText(true);
        reason.setStyle("-fx-font-size: 14px; -fx-text-fill: #F1FAEE;");

        String stats = "Level: " + controller.getCurrentLevel().getName() + "\n"
                + "Residents Evacuated: " + controller.getMap().getEvacuatedCount()
                + " / " + controller.getCurrentLevel().getRequiredRescues() + "\n"
                + "Remaining Turns: " + controller.getRemainingTurns() + "\n"
                + "Final Danger Meter: " + controller.getFloodSystem().getDangerMeter() + "%\n"
                + "Consumable Supplies Used: " + controller.getInventory().getTotalUsedUnits() + " unit(s)\n"
                + "Consumable Supplies Remaining: " + controller.getInventory().getTotalRemainingUnits() + " unit(s)\n"
                + "Bonus Objectives Completed: " + controller.getScoreManager().getObjectivesCompleted() + "\n"
                + "Level Score Earned: " + controller.getScoreManager().getLevelScore() + "\n"
                + "Total Campaign Score: " + controller.getScoreManager().getTotalCampaignScore();

        Label statsLabel = new Label(stats);
        statsLabel.setStyle(
                "-fx-font-size: 13.5px; -fx-text-fill: #E0FBFC; -fx-background-color: #12202B;"
                        + "-fx-padding: 14; -fx-background-radius: 8;"
        );
        statsLabel.setMaxWidth(Double.MAX_VALUE);

        HBox buttons = new HBox(12);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        Button menuBtn = new Button("Return to Menu");
        menuBtn.setStyle("-fx-background-color: #264653; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 16 9 16;");
        menuBtn.setOnAction(e -> {
            soundManager.playButtonClick();
            onReturnMenu.run();
        });

        Button retryBtn = new Button("Retry Level");
        retryBtn.setStyle("-fx-background-color: #F77F00; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 16 9 16;");
        retryBtn.setOnAction(e -> {
            soundManager.playButtonClick();
            onRetryLevel.run();
        });

        buttons.getChildren().addAll(menuBtn, retryBtn);

        if (victory && !campaignComplete) {
            Button nextBtn = new Button("Next Mission");
            nextBtn.setStyle("-fx-background-color: #06D6A0; -fx-text-fill: #101C26; -fx-font-weight: bold; -fx-padding: 9 20 9 20;");
            nextBtn.setOnAction(e -> {
                soundManager.playButtonClick();
                onNextLevel.run();
            });
            buttons.getChildren().add(nextBtn);
        }

        card.getChildren().addAll(title, reason, statsLabel, buttons);
        getChildren().add(card);
    }
}
