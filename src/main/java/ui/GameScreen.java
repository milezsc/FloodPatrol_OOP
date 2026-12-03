package ui;

import game.Action;
import game.ClearDebrisAction;
import game.DeployAction;
import game.GameController;
import game.GameListener;
import game.GameState;
import game.MoveAction;
import game.TurnResult;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.FloodSystem;
import model.GridMap;
import model.Inventory;
import model.Level;
import model.MapTile;
import model.RescueEquipment;
import model.Rescuer;

/**
 * The game window. It shows the model and turns mouse and key input into Actions.
 * It holds no game rules. Every rule lives in the model and game packages.
 */
public final class GameScreen extends BorderPane implements GameListener {
    /** Builds an Action for the chosen tool. One entry per tool, so there is no if/else chain on tool type. */
    private interface ActionFactory {
        Action create(int rescuerIndex, int x, int y);
    }

    private static final String MOVE_TOOL = "Move";
    private static final String LABEL_STYLE = "-fx-text-fill: white; -fx-font-size: 14px;";
    private static final String TITLE_STYLE = "-fx-text-fill: #9ecbff; -fx-font-size: 13px; -fx-font-weight: bold;";
    private static final String STATUS_OK = "-fx-text-fill: white; -fx-font-size: 14px;";
    private static final String STATUS_BAD = "-fx-text-fill: #ff9f8f; -fx-font-size: 14px; -fx-font-weight: bold;";

    private final GameController controller;
    private final Runnable onMenu;
    private final MapView mapView = new MapView();

    private final Map<String, ActionFactory> actions = new LinkedHashMap<>();
    private final Map<String, String> toolLabels = new LinkedHashMap<>();
    private final List<String> toolOrder = new ArrayList<>();
    private final Map<String, ToggleButton> toolButtons = new LinkedHashMap<>();
    private final ToggleGroup toolGroup = new ToggleGroup();
    private final List<ToggleButton> rescuerButtons = new ArrayList<>();
    private ToggleGroup rescuerGroup = new ToggleGroup();
    private final HBox rescuerBox = new HBox(6);

    private final Label levelLabel = new Label();
    private final Label turnLabel = new Label();
    private final Label rescuedLabel = new Label();
    private final Label scoreLabel = new Label();
    private final Label dangerLabel = new Label();
    private final Label waterLabel = new Label();
    private final ProgressBar dangerBar = new ProgressBar(0);
    private final Label hoverLabel = new Label(" ");
    private final Label statusLabel = new Label();
    private final Label toolHint = new Label();
    private final TextArea log = new TextArea();

    private final VBox overlay = new VBox(12);
    private final Label overlayTitle = new Label();
    private final Label overlayText = new Label();
    private final Button nextButton = new Button("Next level");

    private int activeRescuer = 0;
    private String selectedTool = MOVE_TOOL;

    public GameScreen(GameController controller, Runnable onMenu) {
        this.controller = controller;
        this.onMenu = onMenu;
        setStyle("-fx-background-color: #0b2545;");

        buildActionTable();
        setTop(buildHud());
        setCenter(buildCenter());
        setRight(buildSidePanel());
        setBottom(buildStatusBar());

        mapView.setClickHandler(this::onTileClicked);
        mapView.setHoverHandler(this::onTileHover);
        controller.addListener(this);
        appendLog(controller.getMessage());
        refresh();
    }

    /** Stops listening to the game. Call this before the screen is thrown away. */
    public void detach() {
        controller.removeListener(this);
    }

    // ---- GameListener ----

    @Override
    public void onGameChanged(GameController source, String message) {
        appendLog(message);
        statusLabel.setText(message);
        statusLabel.setStyle(STATUS_OK);
        refresh();
    }

    // ---- building the screen ----

    private void buildActionTable() {
        toolOrder.add(MOVE_TOOL);
        toolLabels.put(MOVE_TOOL, "Move");
        actions.put(MOVE_TOOL, (rescuer, x, y) -> new MoveAction(rescuer, x, y));

        for (RescueEquipment tool : controller.getEquipmentList()) {
            final String name = tool.getName();
            toolOrder.add(name);
            toolLabels.put(name, name);
            actions.put(name, (rescuer, x, y) -> new DeployAction(rescuer, name, x, y));
        }

        String clearing = Inventory.clearingToolsName();
        toolOrder.add(clearing);
        toolLabels.put(clearing, "Clear Debris");
        actions.put(clearing, (rescuer, x, y) -> new ClearDebrisAction(rescuer, x, y));
    }

    private HBox buildHud() {
        for (Label label : new Label[] {levelLabel, turnLabel, rescuedLabel, scoreLabel, dangerLabel, waterLabel}) {
            label.setStyle(LABEL_STYLE);
        }
        levelLabel.setStyle(LABEL_STYLE + " -fx-font-weight: bold; -fx-font-size: 17px;");
        dangerBar.setPrefWidth(200);

        HBox danger = new HBox(8, dangerLabel, dangerBar);
        danger.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox hud = new HBox(22, levelLabel, turnLabel, rescuedLabel, scoreLabel, spacer, waterLabel, danger);
        hud.setAlignment(Pos.CENTER_LEFT);
        hud.setPadding(new Insets(10, 14, 10, 14));
        hud.setStyle("-fx-background-color: #13315c;");
        return hud;
    }

    private StackPane buildCenter() {
        overlay.setAlignment(Pos.CENTER);
        overlay.setPadding(new Insets(26));
        overlay.setStyle("-fx-background-color: rgba(8, 20, 40, 0.92); -fx-background-radius: 14;");
        overlay.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        overlayTitle.setStyle("-fx-text-fill: white; -fx-font-size: 30px; -fx-font-weight: bold;");
        overlayText.setStyle("-fx-text-fill: white; -fx-font-size: 15px;");
        overlayText.setWrapText(true);
        overlayText.setMaxWidth(420);

        nextButton.setOnAction(event -> goToNextLevel());
        Button retry = new Button("Try again");
        retry.setOnAction(event -> restart());
        Button menu = new Button("Menu");
        menu.setOnAction(event -> onMenu.run());
        HBox buttons = new HBox(10, nextButton, retry, menu);
        buttons.setAlignment(Pos.CENTER);
        overlay.getChildren().addAll(overlayTitle, overlayText, buttons);
        overlay.setVisible(false);

        StackPane center = new StackPane(mapView, overlay);
        center.setPadding(new Insets(12));
        return center;
    }

    private VBox buildSidePanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(12));
        panel.setPrefWidth(280);
        panel.setStyle("-fx-background-color: #13315c;");

        panel.getChildren().add(title("RESCUER (press Q to switch)"));
        panel.getChildren().add(rescuerBox);
        Label spacesHint = new Label("Each rescuer has 2 spaces. A child or adult takes 1. A senior citizen takes 2.");
        spacesHint.setWrapText(true);
        spacesHint.setStyle("-fx-text-fill: #cfe3ff; -fx-font-size: 12px;");
        panel.getChildren().add(spacesHint);
        panel.getChildren().add(title("PEOPLE ON THE MAP"));
        panel.getChildren().add(legendRow("#f4b400", "C1  Child: 1 space, 150 points"));
        panel.getChildren().add(legendRow("#8e44ad", "A2  Adult: 1 space, 100 points"));
        panel.getChildren().add(legendRow("#16a085", "S3  Senior citizen: 2 spaces, 200 points"));
        Label legendNote = new Label("The letter is the kind and the number is the resident. Points are multiplied by the level number. Hover a tile to read who is there.");
        legendNote.setWrapText(true);
        legendNote.setStyle("-fx-text-fill: #cfe3ff; -fx-font-size: 12px;");
        panel.getChildren().add(legendNote);

        panel.getChildren().add(title("ACTION (keys 1 to " + toolOrder.size() + ")"));
        toolGroup.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> {
            if (newToggle == null) {
                if (oldToggle != null) {
                    oldToggle.setSelected(true);
                }
                return;
            }
            selectedTool = (String) newToggle.getUserData();
            updateToolHint();
        });
        for (String key : toolOrder) {
            ToggleButton button = new ToggleButton();
            button.setUserData(key);
            button.setToggleGroup(toolGroup);
            button.setMaxWidth(Double.MAX_VALUE);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setFocusTraversable(false);
            toolButtons.put(key, button);
            panel.getChildren().add(button);
            for (RescueEquipment tool : controller.getEquipmentList()) {
                if (tool.getName().equals(key)) {
                    button.setTooltip(new Tooltip(tool.getDescription()));
                }
            }
        }
        toolButtons.get(MOVE_TOOL).setSelected(true);

        toolHint.setWrapText(true);
        toolHint.setStyle("-fx-text-fill: #cfe3ff; -fx-font-size: 12px;");
        panel.getChildren().add(toolHint);

        panel.getChildren().add(title("LOG"));
        log.setEditable(false);
        log.setWrapText(true);
        log.setFocusTraversable(false);
        VBox.setVgrow(log, Priority.ALWAYS);
        panel.getChildren().add(log);

        Button restart = new Button("Restart level");
        restart.setFocusTraversable(false);
        restart.setOnAction(event -> restart());
        Button menu = new Button("Menu");
        menu.setFocusTraversable(false);
        menu.setOnAction(event -> onMenu.run());
        panel.getChildren().add(new HBox(8, restart, menu));
        return panel;
    }

    private VBox buildStatusBar() {
        statusLabel.setStyle(STATUS_OK);
        statusLabel.setWrapText(true);
        hoverLabel.setStyle("-fx-text-fill: #9ecbff; -fx-font-size: 12px;");
        VBox bar = new VBox(4, hoverLabel, statusLabel);
        bar.setPadding(new Insets(8, 14, 10, 14));
        bar.setStyle("-fx-background-color: #13315c;");
        return bar;
    }

    private HBox legendRow(String color, String text) {
        Label dot = new Label("\u25CF");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 16px;");
        Label words = new Label(text);
        words.setWrapText(true);
        words.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 12px;");
        return new HBox(6, dot, words);
    }

    private Label title(String text) {
        Label label = new Label(text);
        label.setStyle(TITLE_STYLE);
        return label;
    }

    // ---- input ----

    /** Called by the app for every key press. Returns true if the key was used. */
    public boolean handleKey(KeyEvent event) {
        KeyCode code = event.getCode();
        if (controller.isOver()) {
            if (code == KeyCode.ENTER && nextButton.isVisible()) {
                goToNextLevel();
                return true;
            }
            return false;
        }
        if (code == KeyCode.W || code == KeyCode.UP) {
            step(0, -1);
        } else if (code == KeyCode.S || code == KeyCode.DOWN) {
            step(0, 1);
        } else if (code == KeyCode.A || code == KeyCode.LEFT) {
            step(-1, 0);
        } else if (code == KeyCode.D || code == KeyCode.RIGHT) {
            step(1, 0);
        } else if (code == KeyCode.Q || code == KeyCode.TAB) {
            switchRescuer();
        } else if (code == KeyCode.ESCAPE) {
            selectTool(MOVE_TOOL);
        } else if (code.isDigitKey()) {
            int number = code.getCode() - KeyCode.DIGIT0.getCode();
            if (number >= 1 && number <= toolOrder.size()) {
                selectTool(toolOrder.get(number - 1));
            }
        } else {
            return false;
        }
        return true;
    }

    private void step(int dx, int dy) {
        MapTile here = controller.getMap().getRescuers().get(activeRescuer).getPosition();
        play(new MoveAction(activeRescuer, here.getX() + dx, here.getY() + dy));
    }

    private void switchRescuer() {
        activeRescuer = (activeRescuer + 1) % controller.getMap().getRescuers().size();
        refresh();
    }

    private void selectTool(String key) {
        ToggleButton button = toolButtons.get(key);
        if (button != null && !button.isDisable()) {
            button.setSelected(true);
        }
    }

    private void onTileClicked(int x, int y) {
        if (controller.isOver()) {
            return;
        }
        boolean accepted = play(actions.get(selectedTool).create(activeRescuer, x, y));
        if (accepted && !MOVE_TOOL.equals(selectedTool)) {
            selectTool(MOVE_TOOL);
        }
    }

    private void onTileHover(int x, int y) {
        hoverLabel.setText(describeTile(controller.getMap().getTile(x, y)));
    }

    /** Sends the action to the controller. The controller tells the screen what changed. */
    private boolean play(Action action) {
        TurnResult result = controller.takeTurn(action);
        if (!result.isAccepted()) {
            statusLabel.setStyle(STATUS_BAD);
        }
        return result.isAccepted();
    }

    private void restart() {
        log.clear();
        activeRescuer = 0;
        selectTool(MOVE_TOOL);
        controller.restartLevel();
    }

    private void goToNextLevel() {
        log.clear();
        activeRescuer = 0;
        selectTool(MOVE_TOOL);
        controller.nextLevel();
    }

    // ---- showing the model ----

    private void refresh() {
        Level level = controller.getLevel();
        FloodSystem flood = controller.getFloodSystem();
        GridMap map = controller.getMap();

        levelLabel.setText("Level " + level.getNumber() + ": " + level.getName());
        turnLabel.setText("Turn " + controller.getTurn() + " / " + controller.getTurnLimit());
        rescuedLabel.setText("Rescued " + map.countRescued() + " / " + controller.getRescueTarget());
        scoreLabel.setText(controller.getScoreManager().getResults());
        waterLabel.setText("Water level " + flood.getWaterLevel() + ", rises in " + flood.getTurnsUntilNextRise());
        dangerLabel.setText("Danger " + flood.getDangerLevel() + " / " + flood.getMaxDanger() + " (+" + flood.getDangerPerTurn() + ")");
        dangerBar.setProgress(flood.getDangerLevel() / (double) flood.getMaxDanger());
        dangerBar.setStyle("-fx-accent: " + dangerColor(flood) + ";");

        activeRescuer = Math.min(activeRescuer, map.getRescuers().size() - 1);
        syncRescuerButtons();
        syncToolButtons();
        mapView.draw(controller, activeRescuer);
        updateOverlay();
    }

    private String dangerColor(FloodSystem flood) {
        int danger = flood.getDangerLevel();
        if (danger < 40) {
            return "#27ae60";
        }
        return danger < 70 ? "#f39c12" : "#e74c3c";
    }

    private void syncRescuerButtons() {
        List<Rescuer> rescuers = controller.getMap().getRescuers();
        if (rescuerButtons.size() != rescuers.size()) {
            rebuildRescuerButtons(rescuers.size());
        }
        for (int i = 0; i < rescuers.size(); i++) {
            Rescuer rescuer = rescuers.get(i);
            ToggleButton button = rescuerButtons.get(i);
            button.setText(rescuer.getName() + "  spaces used " + rescuer.getEscortSpaceUsed() + "/" + rescuer.getMaxEscort());
            if (i == activeRescuer) {
                button.setSelected(true);
            }
        }
    }

    private void rebuildRescuerButtons(int count) {
        rescuerBox.getChildren().clear();
        rescuerButtons.clear();
        rescuerGroup = new ToggleGroup();
        rescuerGroup.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> {
            if (newToggle == null) {
                if (oldToggle != null) {
                    oldToggle.setSelected(true);
                }
                return;
            }
            activeRescuer = (Integer) newToggle.getUserData();
            mapView.draw(controller, activeRescuer);
        });
        for (int i = 0; i < count; i++) {
            ToggleButton button = new ToggleButton();
            button.setUserData(i);
            button.setToggleGroup(rescuerGroup);
            button.setFocusTraversable(false);
            rescuerButtons.add(button);
            rescuerBox.getChildren().add(button);
        }
    }

    private void syncToolButtons() {
        Inventory inventory = controller.getInventory();
        for (int i = 0; i < toolOrder.size(); i++) {
            String key = toolOrder.get(i);
            ToggleButton button = toolButtons.get(key);
            if (MOVE_TOOL.equals(key)) {
                button.setText("[" + (i + 1) + "] " + toolLabels.get(key));
                continue;
            }
            int quantity = inventory.getQuantity(key);
            button.setText("[" + (i + 1) + "] " + toolLabels.get(key) + "   x" + quantity);
            button.setDisable(quantity == 0);
        }
        ToggleButton current = toolButtons.get(selectedTool);
        if (current != null && current.isDisable()) {
            toolButtons.get(MOVE_TOOL).setSelected(true);
        }
        updateToolHint();
    }

    private void updateToolHint() {
        String text = "Click a tile next to your rescuer to walk there.";
        for (RescueEquipment tool : controller.getEquipmentList()) {
            if (tool.getName().equals(selectedTool)) {
                text = tool.getDescription() + " Click the target tile.";
            }
        }
        if (Inventory.clearingToolsName().equals(selectedTool)) {
            text = "Hit debris on a tile next to your rescuer. Click the debris tile.";
        }
        toolHint.setText(text);
    }

    private void updateOverlay() {
        GameState state = controller.getState();
        overlay.setVisible(state != GameState.PLAYING);
        if (state == GameState.PLAYING) {
            return;
        }
        boolean won = state == GameState.WON;
        boolean lastLevel = controller.getLevel().getNumber() >= Level.count();
        overlayTitle.setText(won ? (lastLevel ? "You finished FloodPatrol!" : "Level complete!") : "Level failed");
        overlayText.setText(controller.getEndMessage() + "\n" + controller.getScoreManager().getResults());
        nextButton.setVisible(won && !lastLevel);
        nextButton.setManaged(won && !lastLevel);
    }

    private String describeTile(MapTile tile) {
        if (tile == null) {
            return " ";
        }
        StringBuilder text = new StringBuilder();
        text.append('(').append(tile.getX()).append(", ").append(tile.getY()).append(")  ")
                .append(tile.isSafeZone() ? "Safe zone" : tile.getTerrain().getLabel())
                .append(", height ").append(tile.getElevation());
        if (tile.isProtected()) {
            text.append(", sandbags for ").append(tile.getProtectedTurns()).append(" more turn(s)");
        }
        if (tile.getObstacle() != null && !tile.getObstacle().isResolved()) {
            text.append("  |  ").append(tile.getObstacle().getName()).append(": ").append(tile.getObstacle().getHint());
        }
        if (tile.getResident() != null && !tile.getResident().isRescued() && !tile.getResident().isEscorted()) {
            text.append("  |  ").append(tile.getResident().getDisplayName())
                    .append(tile.getResident().isOnRoof() ? " is on a roof" : " is waiting here")
                    .append(", needs ").append(tile.getResident().getEscortSpace()).append(" space(s): \"")
                    .append(tile.getResident().getCallForHelp()).append('"');
        }
        return text.toString();
    }

    private void appendLog(String message) {
        if (message != null && !message.isEmpty()) {
            log.appendText("[" + controller.getTurn() + "] " + message + "\n\n");
        }
    }
}
