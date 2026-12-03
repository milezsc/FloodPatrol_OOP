package ui;

import java.util.function.BiConsumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import model.Level;

/** The start screen: pick a level, read how to play, or quit. */
public final class MenuScreen extends VBox {
    private static final String HOW_TO_PLAY =
            "HOW TO PLAY\n"
            + "Each action uses one turn. After it, the flood rises and the Danger Meter goes up.\n"
            + "Walk residents to the green safe zone. Residents are children, adults and senior citizens.\n"
            + "A rescuer has 2 spaces. A child or adult takes 1 space. A senior citizen takes 2.\n"
            + "Children and senior citizens are worth more points.\n"
            + "Use the ladder for roofs, the rope for gaps, the boat for floodwater, sandbags to keep a tile dry,\n"
            + "and clearing tools to break debris. Win before the turns run out. Lose if Danger reaches 100.\n"
            + "Full Rescue mode requires everyone to be saved; it adds 24 turns, slows Danger to +1 per turn,\n"
            + "and makes the water rise three turns less often. Standard mode keeps the original rules.\n\n"
            + "CONTROLS\n"
            + "Click a tile, or press W A S D or the arrow keys, to move.  Q switches rescuer.\n"
            + "Keys 1 to 6 pick a tool, then click the tile to use it on.  Esc goes back to Move.";

    public MenuScreen(BiConsumer<Integer, Boolean> onPlay, Runnable onQuit, boolean startFullRescue) {
        super(14);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
        setStyle("-fx-background-color: linear-gradient(to bottom, #0b2545, #13315c 60%, #1d4e89);");

        Label title = new Label("FloodPatrol");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 56px; -fx-font-weight: bold;");
        Label tagline = new Label("Choose a rescue mode, then choose a level.");
        tagline.setStyle("-fx-text-fill: #9ecbff; -fx-font-size: 17px;");
        getChildren().addAll(title, tagline);

        CheckBox fullRescue = new CheckBox("Full Rescue: save every resident (extra time, slower flood)");
        fullRescue.setSelected(startFullRescue);
        fullRescue.setStyle("-fx-text-fill: white; -fx-font-size: 15px;");
        getChildren().add(fullRescue);

        for (int number = 1; number <= Level.count(); number++) {
            Level level = Level.of(number);
            final int chosen = number;
            int residentCount = level.buildMap().getResidents().size();
            Button play = new Button();
            Runnable updateLabel = () -> {
                boolean all = fullRescue.isSelected();
                int goal = all ? residentCount : level.getRescueTarget();
                String objective = all ? "rescue all " + goal : "rescue " + goal;
                play.setText("Level " + chosen + ": " + level.getName() + "   (" + objective + " in "
                        + level.getTurnLimit(all) + " turns)");
            };
            updateLabel.run();
            fullRescue.selectedProperty().addListener((observable, wasSelected, isSelected) -> updateLabel.run());
            play.setPrefWidth(500);
            play.setStyle("-fx-font-size: 16px;");
            play.setOnAction(event -> onPlay.accept(chosen, fullRescue.isSelected()));
            getChildren().add(play);
        }

        Label help = new Label(HOW_TO_PLAY);
        help.setWrapText(true);
        help.setMaxWidth(720);
        help.setStyle("-fx-text-fill: #dbe9ff; -fx-font-size: 13px;");
        help.setPadding(new Insets(16, 0, 6, 0));
        getChildren().add(help);

        Button quit = new Button("Quit");
        quit.setOnAction(event -> onQuit.run());
        getChildren().add(quit);
    }
}
