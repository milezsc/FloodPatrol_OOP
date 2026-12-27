package com.floodpatrol.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class SettingsView extends StackPane {
    public SettingsView(
            SoundManager soundManager,
            boolean initialGridOverlay,
            boolean initialRainEnabled,
            java.util.function.Consumer<Boolean> onToggleGrid,
            java.util.function.Consumer<Boolean> onToggleRain,
            Runnable onBack
    ) {
        setStyle("-fx-background-color: #101C26;");

        VBox box = new VBox(16);
        box.setMaxWidth(420);
        box.setPadding(new Insets(28));
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle(
                "-fx-background-color: #1A2B38; -fx-background-radius: 12;"
                        + "-fx-border-color: #FFD166; -fx-border-width: 2; -fx-border-radius: 12;"
        );

        Label title = new Label("SETTINGS");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #FFD166;");

        CheckBox soundCheck = new CheckBox("Enable Synthesized Sound Effects");
        soundCheck.setSelected(soundManager.isSoundEnabled());
        soundCheck.setStyle("-fx-text-fill: #F1FAEE; -fx-font-size: 13.5px;");
        soundCheck.setOnAction(e -> soundManager.setSoundEnabled(soundCheck.isSelected()));

        CheckBox gridCheck = new CheckBox("Show Subtle Tactical Grid Lines");
        gridCheck.setSelected(initialGridOverlay);
        gridCheck.setStyle("-fx-text-fill: #F1FAEE; -fx-font-size: 13.5px;");
        gridCheck.setOnAction(e -> onToggleGrid.accept(gridCheck.isSelected()));

        CheckBox rainCheck = new CheckBox("Enable Animated Typhoon Rainfall");
        rainCheck.setSelected(initialRainEnabled);
        rainCheck.setStyle("-fx-text-fill: #F1FAEE; -fx-font-size: 13.5px;");
        rainCheck.setOnAction(e -> onToggleRain.accept(rainCheck.isSelected()));

        Button backBtn = new Button("Save & Return");
        backBtn.setStyle("-fx-background-color: #06D6A0; -fx-text-fill: #101C26; -fx-font-weight: bold; -fx-padding: 9 20 9 20;");
        backBtn.setOnAction(e -> {
            soundManager.playButtonClick();
            onBack.run();
        });

        box.getChildren().addAll(title, soundCheck, gridCheck, rainCheck, backBtn);
        getChildren().add(box);
    }
}
