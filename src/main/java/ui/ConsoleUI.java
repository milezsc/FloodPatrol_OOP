package ui;

import game.Action;
import game.ClearDebrisAction;
import game.DeployAction;
import game.GameController;
import game.GameListener;
import game.GameState;
import game.MoveAction;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import model.FloodSystem;
import model.GridMap;
import model.Inventory;
import model.MapTile;
import model.Obstacle;
import model.RescueEquipment;
import model.Rescuer;
import model.Resident;
import model.TileState;

/**
 * Text version of the game. It has no JavaFX imports, so it works on any Java 17 install.
 * Like the JavaFX screens it only watches the model through GameListener and sends Actions
 * to the GameController. It holds no game rules.
 */
public final class ConsoleUI implements GameListener {
    private static final int BAR_WIDTH = 20;
    private static final String CLEAR_COMMAND = "clear";
    /** Picture data only: which letter draws which obstacle. */
    private static final Map<String, String> OBSTACLE_SYMBOLS = Map.of(
            "Debris", "D", "Deep water", "W", "Damaged bridge", "X");

    private final GameController controller;
    private final BufferedReader reader;
    private final PrintStream out;
    private int activeRescuer = 0;
    private boolean running = true;

    public ConsoleUI(GameController controller, InputStream in, PrintStream out) {
        this.controller = controller;
        this.reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.out = out;
        this.controller.addListener(this);
    }

    /** Reads commands until the player quits or the input ends. */
    public void run() {
        out.println("=== FloodPatrol (console mode) ===");
        out.println("Type 'help' to see the commands.");
        out.println();
        show(controller.getMessage());
        while (running) {
            out.print("> ");
            out.flush();
            String line;
            try {
                line = reader.readLine();
            } catch (IOException e) {
                break;
            }
            if (line == null) {
                break;
            }
            handle(line);
        }
        out.println("Thanks for playing FloodPatrol. " + controller.getScoreManager().getResults());
    }

    @Override
    public void onGameChanged(GameController source, String message) {
        show(message);
    }

    // ---- input ----

    /** Runs one typed command. Public so tests can drive the game without a keyboard. */
    public void handle(String line) {
        String[] words = line.trim().toLowerCase(Locale.ROOT).split("\\s+");
        String command = words[0];
        if (command.isEmpty()) {
            return;
        }
        switch (command) {
            case "help", "h", "?" -> out.println(helpText());
            case "quit", "q", "exit" -> running = false;
            case "map", "m" -> show("");
            case "people", "p" -> showPeople();
            case "restart" -> {
                controller.restartLevel();
                activeRescuer = 0;
            }
            case "next" -> nextLevel();
            case "who", "r" -> selectRescuer(words);
            case "w", "up" -> step(0, -1);
            case "s", "down" -> step(0, 1);
            case "a", "left" -> step(-1, 0);
            case "d", "right" -> step(1, 0);
            case "move" -> withTile(words, (x, y) -> new MoveAction(activeRescuer, x, y));
            case CLEAR_COMMAND -> withTile(words, (x, y) -> new ClearDebrisAction(activeRescuer, x, y));
            default -> useTool(command, words);
        }
    }

    private void nextLevel() {
        if (controller.getState() != GameState.WON) {
            out.println("Finish this level first. You can type 'restart' to try again.");
        } else if (controller.nextLevel()) {
            activeRescuer = 0;
        } else {
            out.println("That was the last level. You finished FloodPatrol! " + controller.getScoreManager().getResults());
        }
    }

    private void selectRescuer(String[] words) {
        int count = controller.getMap().getRescuers().size();
        Integer number = words.length > 1 ? parseNumber(words[1]) : null;
        if (number == null || number < 1 || number > count) {
            out.println("Use 'who 1' to 'who " + count + "' to pick a rescuer.");
            return;
        }
        activeRescuer = number - 1;
        show("You are now controlling " + controller.getMap().getRescuers().get(activeRescuer).getName() + ".");
    }

    private void step(int dx, int dy) {
        Rescuer rescuer = controller.getMap().getRescuers().get(activeRescuer);
        MapTile here = rescuer.getPosition();
        controller.takeTurn(new MoveAction(activeRescuer, here.getX() + dx, here.getY() + dy));
    }

    /** Any other word is matched against the tool names, so new tools need no new code here. */
    private void useTool(String word, String[] words) {
        RescueEquipment match = null;
        if (word.length() >= 3) {
            for (RescueEquipment tool : controller.getEquipmentList()) {
                if (tool.getName().toLowerCase(Locale.ROOT).contains(word)) {
                    match = tool;
                    break;
                }
            }
        }
        if (match == null) {
            out.println("I do not know '" + word + "'. Type 'help' to see the commands.");
            return;
        }
        final String toolName = match.getName();
        withTile(words, (x, y) -> new DeployAction(activeRescuer, toolName, x, y));
    }

    private void withTile(String[] words, ActionFactory factory) {
        if (words.length < 3) {
            out.println("Please give a tile, for example: " + words[0] + " 3 2");
            return;
        }
        Integer x = parseNumber(words[1]);
        Integer y = parseNumber(words[2]);
        if (x == null || y == null) {
            out.println("The tile must be two numbers, for example: " + words[0] + " 3 2");
            return;
        }
        controller.takeTurn(factory.create(x, y));
    }

    private Integer parseNumber(String text) {
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Builds an Action from a tile. */
    private interface ActionFactory {
        Action create(int x, int y);
    }

    // ---- output ----

    private void show(String message) {
        out.println();
        out.println(render());
        if (message != null && !message.isEmpty()) {
            out.println(message);
        }
        if (controller.isOver()) {
            out.println(controller.getScoreManager().getResults()
                    + ". Type 'next' (after a win), 'restart' or 'quit'.");
        }
    }

    /** The whole screen as text: status lines, the map and the equipment list. */
    public String render() {
        StringBuilder sb = new StringBuilder();
        FloodSystem flood = controller.getFloodSystem();
        GridMap map = controller.getMap();

        sb.append("Level ").append(controller.getLevel().getNumber()).append(": ")
                .append(controller.getLevel().getName())
                .append("  |  Turn ").append(controller.getTurn()).append('/').append(controller.getTurnLimit())
                .append("  |  Rescued ").append(map.countRescued()).append('/').append(controller.getRescueTarget())
                .append("  |  ").append(controller.getScoreManager().getResults()).append('\n');
        sb.append("Danger ").append(dangerBar(flood)).append(' ').append(flood.getDangerLevel()).append('/')
                .append(flood.getMaxDanger()).append(" (+").append(flood.getDangerPerTurn()).append(" each turn)")
                .append("  |  Water level ").append(flood.getWaterLevel())
                .append(", rises in ").append(flood.getTurnsUntilNextRise()).append(" turn(s)\n\n");

        sb.append("     ");
        for (int x = 0; x < map.getWidth(); x++) {
            sb.append(String.format("%-6d", x));
        }
        sb.append('\n');
        for (int y = 0; y < map.getHeight(); y++) {
            sb.append(String.format("%3d  ", y));
            for (int x = 0; x < map.getWidth(); x++) {
                sb.append(String.format("%-6s", cell(map.getTile(x, y))));
            }
            sb.append('\n');
        }
        sb.append('\n');

        List<Rescuer> rescuers = map.getRescuers();
        for (int i = 0; i < rescuers.size(); i++) {
            sb.append(i == activeRescuer ? " > " : "   ").append(describe(rescuers.get(i))).append('\n');
        }
        sb.append("Tools: ").append(toolList(controller.getInventory())).append('\n');
        return sb.toString();
    }

    private String describe(Rescuer rescuer) {
        MapTile at = rescuer.getPosition();
        StringBuilder sb = new StringBuilder(rescuer.getName());
        sb.append(" at (").append(at.getX()).append(',').append(at.getY()).append(')');
        if (rescuer.isOnBoat()) {
            sb.append(", on the boat");
        }
        sb.append(", carrying ");
        if (rescuer.getEscorted().isEmpty()) {
            sb.append("nobody");
        } else {
            for (int i = 0; i < rescuer.getEscorted().size(); i++) {
                sb.append(i > 0 ? ", " : "").append(rescuer.getEscorted().get(i).getDisplayName());
            }
        }
        sb.append(" (").append(rescuer.getEscortSpaceLeft()).append(" of ").append(rescuer.getMaxEscort())
                .append(" spaces free)");
        return sb.toString();
    }

    private String toolList(Inventory inventory) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : inventory.getAll().entrySet()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(entry.getKey()).append(" x").append(entry.getValue());
        }
        return sb.toString();
    }

    private String dangerBar(FloodSystem flood) {
        int filled = flood.getDangerLevel() * BAR_WIDTH / flood.getMaxDanger();
        return "[" + "#".repeat(filled) + ".".repeat(BAR_WIDTH - filled) + "]";
    }

    /** Five characters: ground symbol, sandbag mark, then who is on the tile (up to three characters). */
    private String cell(MapTile tile) {
        return groundSymbol(tile) + (tile.isProtected() ? "=" : " ") + String.format("%-3s", occupantSymbol(tile));
    }

    private String groundSymbol(MapTile tile) {
        Obstacle obstacle = tile.getObstacle();
        if (obstacle != null && !obstacle.isResolved()) {
            return OBSTACLE_SYMBOLS.getOrDefault(obstacle.getName(), "?");
        }
        if (tile.isSafeZone()) {
            return "S";
        }
        TileState terrain = tile.getTerrain();
        return switch (terrain) {
            case FLOODED -> "~";
            case BLOCKED -> "#";
            default -> String.valueOf(tile.getElevation());
        };
    }

    private String occupantSymbol(MapTile tile) {
        for (Rescuer rescuer : controller.getMap().getRescuers()) {
            if (rescuer.getPosition() == tile) {
                return rescuer.getName();
            }
        }
        Resident resident = tile.getResident();
        if (resident != null && !resident.isRescued() && !resident.isEscorted()) {
            int number = controller.getMap().getResidents().indexOf(resident) + 1;
            return (resident.isOnRoof() ? "^" : "") + typeLetter(resident) + number;
        }
        return "";
    }

    /** c for child, a for adult, s for senior citizen (the first letter of the type name). */
    private String typeLetter(Resident resident) {
        return resident.getTypeName().substring(0, 1).toLowerCase(Locale.ROOT);
    }

    /** Lists every resident: who they are, what they need, and where they are. */
    private void showPeople() {
        out.println();
        out.println("PEOPLE (the label matches the map; points are multiplied by the level number)");
        List<Resident> all = controller.getMap().getResidents();
        for (int i = 0; i < all.size(); i++) {
            Resident resident = all.get(i);
            String where;
            if (resident.isRescued()) {
                where = "safe";
            } else if (resident.isEscorted()) {
                where = "walking with " + resident.getEscort().getName();
            } else {
                MapTile at = resident.getPosition();
                where = (resident.isOnRoof() ? "on a roof at (" : "waiting at (") + at.getX() + "," + at.getY() + ")";
            }
            int space = resident.getEscortSpace();
            out.println(String.format("  %-4s %-30s %-9s %-14s %s",
                    typeLetter(resident) + (i + 1), resident.getDisplayName(),
                    space + (space == 1 ? " space" : " spaces"), resident.getRescuePoints() + " points", where));
        }
        out.println();
    }

    private String helpText() {
        StringBuilder sb = new StringBuilder();
        sb.append("HOW TO PLAY\n");
        sb.append("  Each action uses one turn. Then the flood rises. Refused actions do not use a turn.\n");
        sb.append("  Walk residents to the S zone before the turns run out or Danger reaches 100.\n");
        sb.append("  A rescuer has 2 spaces. A child or an adult takes 1. A senior citizen takes 2.\n");
        sb.append("  Children are worth 150 points, adults 100, senior citizens 200 (times the level number).\n\n");
        sb.append("COMMANDS\n");
        sb.append("  w a s d             move the active rescuer up, left, down or right\n");
        sb.append("  move X Y            move to a next-door tile\n");
        sb.append("  who N               control rescuer N (1, 2, ...)\n");
        for (RescueEquipment tool : controller.getEquipmentList()) {
            sb.append(String.format("  %-19s%s%n", shortWord(tool) + " X Y", tool.getDescription()));
        }
        sb.append("  clear X Y           hit debris next to you with Clearing Tools\n");
        sb.append("  people              list every resident, what they need and where they are\n");
        sb.append("  map                 show the map again\n");
        sb.append("  restart / next      replay this level / go to the next level after a win\n");
        sb.append("  quit                leave the game\n\n");
        sb.append("MAP SYMBOLS\n");
        sb.append("  0-9 dry ground (the number is its height)   ~ floodwater   # wall or house\n");
        sb.append("  S safe zone   D debris   W deep water   X damaged bridge   = sandbags on the tile\n");
        sb.append("  R1 R2 rescuers   c1 = child, a2 = adult, s3 = senior citizen (the number is the resident)\n");
        sb.append("  ^ in front of a resident (^c1) means they wait on a roof\n");
        return sb.toString();
    }

    private String shortWord(RescueEquipment tool) {
        String name = tool.getName().toLowerCase(Locale.ROOT);
        int space = name.lastIndexOf(' ');
        String word = space >= 0 ? name.substring(space + 1) : name;
        return word.endsWith("s") ? word.substring(0, word.length() - 1) : word;
    }
}
