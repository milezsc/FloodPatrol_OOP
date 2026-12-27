package com.floodpatrol.app;

import com.floodpatrol.game.GameController;
import com.floodpatrol.game.MissionStatus;
import com.floodpatrol.ui.GameView;
import com.floodpatrol.ui.HowToPlayView;
import com.floodpatrol.ui.MainMenuView;
import com.floodpatrol.ui.MissionBriefingView;
import com.floodpatrol.ui.ResultView;
import com.floodpatrol.ui.SettingsView;
import com.floodpatrol.ui.SoundManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class FloodPatrolApp extends Application {
    private Stage primaryStage;
    private GameController controller;
    private SoundManager soundManager;
    private int unlockedLevel;
    private boolean gridOverlayEnabled;
    private boolean rainEnabled;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.controller = new GameController();
        this.soundManager = new SoundManager();
        this.unlockedLevel = 1;
        this.gridOverlayEnabled = false;
        this.rainEnabled = true;

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double initialWidth = Math.min(1340, screenBounds.getWidth() * 0.94);
        double initialHeight = Math.min(760, screenBounds.getHeight() * 0.92);

        primaryStage.setTitle("FloodPatrol - 2D Barangay Rescue Strategy");
        primaryStage.setMinWidth(920);
        primaryStage.setMinHeight(580);
        primaryStage.setWidth(initialWidth);
        primaryStage.setHeight(initialHeight);

        showMainMenu();
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    private void showMainMenu() {
        MainMenuView menu = new MainMenuView(
                unlockedLevel,
                soundManager,
                this::openBriefingForLevel,
                this::showHowToPlay,
                this::showSettings,
                Platform::exit
        );
        setRootScene(menu);
    }

    private void showHowToPlay() {
        HowToPlayView howToPlay = new HowToPlayView(
                soundManager,
                this::showMainMenu
        );
        setRootScene(howToPlay);
    }

    private void showSettings() {
        SettingsView settings = new SettingsView(
                soundManager,
                gridOverlayEnabled,
                rainEnabled,
                val -> gridOverlayEnabled = val,
                val -> rainEnabled = val,
                this::showMainMenu
        );
        setRootScene(settings);
    }

    private void openBriefingForLevel(int levelNumber) {
        controller.startLevel(levelNumber);
        MissionBriefingView briefing = new MissionBriefingView(
                controller.getCurrentLevel(),
                soundManager,
                this::launchGameplayView,
                this::showMainMenu
        );
        setRootScene(briefing);
    }

    private void launchGameplayView() {
        GameView gameView = new GameView(
                controller,
                soundManager,
                this::showResultScreen,
                this::showMainMenu
        );
        gameView.getMapView().setShowGridOverlay(gridOverlayEnabled);
        gameView.getMapView().setShowRain(rainEnabled);
        setRootScene(gameView);
        gameView.requestFocus();
    }

    private void showResultScreen() {
        if (controller.getMissionStatus() == MissionStatus.VICTORY) {
            unlockedLevel = Math.max(unlockedLevel, Math.min(3, controller.getCurrentLevel().getLevelNumber() + 1));
        }
        ResultView resultView = new ResultView(
                controller,
                soundManager,
                () -> {
                    controller.advanceToNextLevel();
                    openBriefingForLevel(controller.getCurrentLevel().getLevelNumber());
                },
                () -> {
                    controller.retryCurrentLevel();
                    launchGameplayView();
                },
                this::showMainMenu
        );
        setRootScene(resultView);
    }

    private void setRootScene(javafx.scene.Parent root) {
        if (primaryStage.getScene() == null) {
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double w = Math.min(1340, screenBounds.getWidth() * 0.94);
            double h = Math.min(760, screenBounds.getHeight() * 0.92);
            primaryStage.setScene(new Scene(root, w, h));
        } else {
            primaryStage.getScene().setRoot(root);
        }
    }
}
