package com.floodpatrol.ui;

import com.floodpatrol.model.LevelFactory;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Collections;
import java.util.function.IntConsumer;

public class MainMenuView extends StackPane {
    public MainMenuView(
            int unlockedLevel,
            SoundManager soundManager,
            IntConsumer onStartLevel,
            Runnable onOpenHowToPlay,
            Runnable onOpenSettings,
            Runnable onExit
    ) {
        Canvas backdropCanvas = new Canvas(1280, 720);
        PixelArtRenderer renderer = new PixelArtRenderer();
        var demoMap = LevelFactory.createLevel(2).getMap();
        long startNano = System.nanoTime();

        widthProperty().addListener((o, ov, nv) -> backdropCanvas.setWidth(nv.doubleValue()));
        heightProperty().addListener((o, ov, nv) -> backdropCanvas.setHeight(nv.doubleValue()));

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double elapsed = (now - startNano) / 1_000_000_000.0;
                renderer.renderMap(
                        backdropCanvas.getGraphicsContext2D(),
                        demoMap,
                        demoMap.getRescuers().get(0),
                        null,
                        Collections.emptySet(),
                        null,
                        false,
                        true,
                        elapsed
                );
            }
        };
        timer.start();

        VBox card = new VBox(14);
        card.setMaxWidth(450);
        card.setPadding(new Insets(28));
        card.setAlignment(Pos.CENTER);
        card.setStyle(
                "-fx-background-color: rgba(16, 28, 38, 0.92);"
                        + "-fx-background-radius: 14; -fx-border-color: #FFD166; -fx-border-width: 2; -fx-border-radius: 14;"
        );

        Label title = new Label("FLOODPATROL");
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #FFD166;");

        Label subtitle = new Label("2D Barangay Typhoon Rescue Strategy");
        subtitle.setStyle("-fx-font-size: 15px; -fx-text-fill: #E0FBFC;");

        Button newGameBtn = createMenuButton("New Game (Level 1)");
        newGameBtn.setOnAction(e -> {
            soundManager.playButtonClick();
            onStartLevel.accept(1);
        });

        HBox levelSelectBox = new HBox(10);
        levelSelectBox.setAlignment(Pos.CENTER);
        for (int lvl = 1; lvl <= 3; lvl++) {
            final int chosen = lvl;
            Button lvlBtn = new Button("Level " + lvl);
            lvlBtn.setDisable(lvl > unlockedLevel);
            lvlBtn.setStyle(
                    "-fx-background-color: #2A9D8F; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16 8 16;"
            );
            lvlBtn.setOnAction(e -> {
                soundManager.playButtonClick();
                onStartLevel.accept(chosen);
            });
            levelSelectBox.getChildren().add(lvlBtn);
        }

        Button howToPlayBtn = createMenuButton("How to Play");
        howToPlayBtn.setOnAction(e -> {
            soundManager.playButtonClick();
            onOpenHowToPlay.run();
        });

        Button settingsBtn = createMenuButton("Settings");
        settingsBtn.setOnAction(e -> {
            soundManager.playButtonClick();
            onOpenSettings.run();
        });

        Button exitBtn = createMenuButton("Exit");
        exitBtn.setOnAction(e -> {
            soundManager.playButtonClick();
            onExit.run();
        });

        card.getChildren().addAll(title, subtitle, newGameBtn, levelSelectBox, howToPlayBtn, settingsBtn, exitBtn);
        getChildren().addAll(backdropCanvas, card);
    }

    private Button createMenuButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(
                "-fx-background-color: #264653; -fx-text-fill: #FFFFFF; -fx-font-size: 15px;"
                        + "-fx-font-weight: bold; -fx-padding: 10 18 10 18; -fx-background-radius: 8;"
        );
        return btn;
    }
}
