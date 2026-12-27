package ui;

import game.GameController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import model.Level;

/**
 * The JavaFX window. app.Main starts it by name, so the console game still works without JavaFX.
 * Use --level=N to skip the menu and start on level N.
 */
public final class FloodPatrolApp extends Application {
    private static final String LEVEL_FLAG = "--level=";

    private GameController controller;
    private Scene scene;
    private GameScreen gameScreen;
    private boolean fullRescueMode;

    /** Opens the window and blocks until it is closed. */
    public static void launchApp(String[] args) {
        Application.launch(FloodPatrolApp.class, args);
    }

    @Override
    public void start(Stage stage) {
        fullRescueMode = getParameters().getRaw().contains("--all");
        scene = new Scene(createMenu(), 1180, 720);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (gameScreen != null && gameScreen.handleKey(event)) {
                event.consume();
            }
        });
        stage.setTitle("FloodPatrol");
        stage.setMinWidth(980);
        stage.setMinHeight(660);
        stage.setScene(scene);
        stage.show();

        int requested = requestedLevel();
        if (requested > 0) {
            startGame(requested, fullRescueMode);
        }
    }

    @Override
    public void stop() {
        closeGame();
    }

    private void startGame(int levelNumber, boolean selectedFullRescue) {
        fullRescueMode = selectedFullRescue;
        closeGame();
        controller = new GameController(levelNumber, fullRescueMode);
        gameScreen = new GameScreen(controller, this::showMenu);
        scene.setRoot(gameScreen);
    }

    private MenuScreen createMenu() {
        return new MenuScreen(this::startGame, Platform::exit, fullRescueMode);
    }

    private void showMenu() {
        closeGame();
        scene.setRoot(createMenu());
    }

    private void closeGame() {
        if (gameScreen != null) {
            gameScreen.detach();
            gameScreen = null;
        }
    }

    /** Returns the level from --level=N, or 0 if none was given. */
    private int requestedLevel() {
        for (String arg : getParameters().getRaw()) {
            if (arg.startsWith(LEVEL_FLAG)) {
                try {
                    int number = Integer.parseInt(arg.substring(LEVEL_FLAG.length()));
                    if (number >= 1 && number <= Level.count()) {
                        return number;
                    }
                } catch (NumberFormatException e) {
                    return 0;
                }
            }
        }
        return 0;
    }
}
