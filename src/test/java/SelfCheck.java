import game.Action;
import game.ClearDebrisAction;
import game.DeployAction;
import game.GameController;
import game.GameState;
import game.MoveAction;
import game.TurnResult;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import model.Adult;
import model.Child;
import model.FloodSystem;
import model.GridMap;
import model.InvalidMoveException;
import model.Inventory;
import model.Level;
import model.RescueEquipment;
import model.Rescuer;
import model.Resident;
import model.ScoreManager;
import model.SeniorCitizen;
import ui.ConsoleUI;

/**
 * Plain Java checks (no test library needed). Run from the project folder. The README shows the
 * exact commands (they compile model, game, ConsoleUI, Main and this file, so JavaFX is not needed):
 *   javac -d out src/main/java/model/*.java src/main/java/game/*.java \
 *         src/main/java/ui/ConsoleUI.java src/main/java/app/Main.java src/test/java/SelfCheck.java
 *   java -cp out SelfCheck
 * Each step of a scripted game is "R1 move 3 2", "R2 clear 5 3", or "R1 ladder 3 2" (any tool word).
 */
public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    private static final String[] LEVEL_1 = {
        "R2 clear 5 3",
        "R2 move 5 3", "R2 move 6 3", "R2 move 7 3", "R2 move 6 3", "R2 move 5 3",
        "R2 move 5 2", "R2 move 5 1", "R2 move 6 1",
        "R1 ladder 3 2",
        "R1 move 2 1", "R1 move 3 1", "R1 move 4 1", "R1 move 5 1", "R1 move 5 0", "R1 move 6 0",
    };

    private static final String[] LEVEL_1_FULL_RESCUE = {
        "R1 move 1 2", "R1 move 0 2", "R1 move 0 3", "R1 move 0 2", "R1 move 1 2", "R1 move 2 2",
        "R1 move 2 1", "R1 move 2 0", "R1 move 3 0", "R1 move 4 0", "R1 move 5 0", "R1 move 6 0",
        "R2 clear 5 3", "R2 move 5 3", "R2 move 6 3", "R2 move 7 3", "R2 move 6 3", "R2 move 5 3",
        "R2 move 5 2", "R2 move 5 1", "R2 move 6 1",
        "R2 move 5 1", "R2 move 5 2", "R2 move 4 2", "R2 move 4 1", "R2 move 4 2", "R2 ladder 3 2",
        "R2 move 5 2", "R2 move 5 1", "R2 move 6 1",
        "R1 move 5 0", "R1 move 4 0", "R1 move 3 0", "R1 move 2 0", "R1 move 1 0", "R1 move 2 0",
        "R1 move 3 0", "R1 move 4 0", "R1 move 5 0", "R1 move 6 0",
    };

    private static final String[] LEVEL_2 = {
        "R2 move 2 4", "R2 move 3 4", "R2 rope 5 4",
        "R2 move 3 3", "R2 move 2 3", "R2 move 2 2", "R2 move 2 1", "R2 move 1 1",
        "R1 rope 4 2", "R1 move 4 2", "R1 clear 5 2", "R1 move 5 2", "R1 ladder 5 1",
        "R1 move 6 2", "R1 move 5 2", "R1 move 4 2", "R1 move 3 2", "R1 move 3 1", "R1 move 2 1", "R1 move 2 0", "R1 move 1 0",
    };

    private static final String[] LEVEL_3 = {
        "R1 move 2 3", "R1 move 2 2", "R1 move 3 2", "R1 move 4 2",
        "R1 clear 4 1", "R1 clear 4 1", "R1 move 4 1", "R1 ladder 3 1", "R1 ladder 5 1", "R1 move 4 2",
        "R2 move 7 3", "R2 boat 8 3", "R2 move 9 3", "R2 move 10 3", "R2 move 10 2",
        "R2 move 9 2", "R2 move 8 2", "R2 move 7 2", "R2 move 6 2", "R2 move 5 2",
    };

    public static void main(String[] args) throws Exception {
        testScriptedWin(1, LEVEL_1);
        testScriptedWin(2, LEVEL_2);
        testScriptedWin(3, LEVEL_3);
        testRunningOutOfTurns();
        testDangerStaysInRange();
        testInventoryNeverBelowZero();
        testRefusedActionsCostNoTurn();
        testInvalidMoveException();
        testScoreOverloads();
        testResidentTypes();
        testSpacesAndPoints();
        testLevelSettings();
        testRescueModes();
        testEncapsulationByReflection();
        testSourceRules();
        testConsoleGame();

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---- checks ----

    private static void testScriptedWin(int levelNumber, String[] script) {
        GameController game = new GameController(levelNumber);
        String problem = play(game, script);
        check("Level " + levelNumber + " can be won with the planned moves (" + game.getTurn() + " of "
                + game.getLevel().getTurnLimit() + " turns, danger " + game.getFloodSystem().getDangerLevel() + ")",
                problem == null && game.getState() == GameState.WON, problem == null ? game.getEndMessage() : problem);
        check("Level " + levelNumber + " score is above zero after a win", game.getScoreManager().getPoints() > 0, "");
    }

    private static void testRunningOutOfTurns() {
        GameController game = new GameController(1);
        for (int i = 0; i < 40 && !game.isOver(); i++) {
            game.takeTurn(new MoveAction(0, 2, i % 2 == 0 ? 1 : 2));
        }
        check("Doing nothing useful loses the level when turns run out",
                game.getState() == GameState.LOST && game.getTurn() == game.getLevel().getTurnLimit(), game.getState() + " " + game.getTurn());
        TurnResult after = game.takeTurn(new MoveAction(0, 2, 1));
        check("No actions are accepted after the level is over", !after.isAccepted(), after.getMessage());
    }

    private static void testDangerStaysInRange() {
        FloodSystem flood = new FloodSystem(4, 3);
        flood.raiseDanger(250);
        check("Danger is capped at 100", flood.getDangerLevel() == 100 && flood.isCritical(), "" + flood.getDangerLevel());
        flood.raiseDanger(-500);
        check("Danger never goes below 0", flood.getDangerLevel() == 0 && !flood.isCritical(), "" + flood.getDangerLevel());

        Level level = Level.of(3);
        GridMap map = level.buildMap();
        FloodSystem real = level.createFloodSystem();
        for (int i = 0; i < 60; i++) {
            real.advanceTurn(map);
        }
        check("Danger stays at 100 or less however long the flood runs", real.getDangerLevel() == 100, "" + real.getDangerLevel());

        GameController game = new GameController(3);
        game.getFloodSystem().raiseDanger(98);
        game.takeTurn(new MoveAction(0, 2, 3));
        check("A full Danger Meter loses the level", game.getState() == GameState.LOST && game.getEndMessage().contains("Danger"),
                game.getState() + " / " + game.getEndMessage());
    }

    private static void testInventoryNeverBelowZero() {
        Inventory inventory = new Inventory();
        inventory.addEquipment("Rescue Rope", 1);
        boolean first = inventory.useEquipment("Rescue Rope");
        boolean second = inventory.useEquipment("Rescue Rope");
        boolean unknown = inventory.useEquipment("Jet Ski");
        check("Inventory gives out an item only while stock remains", first && !second && !unknown, "");
        check("Inventory quantity never goes below zero", inventory.getQuantity("Rescue Rope") == 0, "" + inventory.getQuantity("Rescue Rope"));
        boolean refused = false;
        try {
            inventory.addEquipment("Rescue Rope", -3);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check("Adding a negative amount is refused", refused && inventory.getQuantity("Rescue Rope") == 0, "");
        try {
            inventory.getAll().put("Rescue Rope", 99);
            check("The inventory map cannot be changed from outside", false, "put succeeded");
        } catch (UnsupportedOperationException e) {
            check("The inventory map cannot be changed from outside", true, "");
        }

        GameController game = new GameController(1);
        int start = game.getInventory().getQuantity("Sandbags");
        for (int i = 0; i < start + 3; i++) {
            game.takeTurn(new DeployAction(0, "sandbags", 2, 2));
        }
        check("Using more sandbags than owned never makes a negative count", game.getInventory().getQuantity("Sandbags") >= 0, "");
    }

    private static void testRefusedActionsCostNoTurn() {
        GameController game = new GameController(1);
        int dangerBefore = game.getFloodSystem().getDangerLevel();
        TurnResult wall = game.takeTurn(new MoveAction(0, 3, 2));
        TurnResult far = game.takeTurn(new MoveAction(0, 7, 3));
        TurnResult water = game.takeTurn(new DeployAction(0, "boat", 2, 1));
        check("Refused actions do not use a turn or raise danger",
                !wall.isAccepted() && !far.isAccepted() && !water.isAccepted() && game.getTurn() == 0
                        && game.getFloodSystem().getDangerLevel() == dangerBefore,
                wall.getMessage() + " | " + far.getMessage() + " | " + water.getMessage());
        TurnResult unknownRescuer = game.takeTurn(new MoveAction(7, 1, 1));
        check("A rescuer number that does not exist is refused", !unknownRescuer.isAccepted(), unknownRescuer.getMessage());
    }

    private static void testInvalidMoveException() {
        GameController game = new GameController(1);
        String[] bad = {"off the map", "two tiles away", "onto the other rescuer"};
        int[][] targets = {{-1, 2}, {2, 0}, {5, 2}};
        for (int i = 0; i < bad.length; i++) {
            boolean thrown = false;
            try {
                game.getMap().moveRescuer(game.getMap().getRescuers().get(0), targets[i][0], targets[i][1]);
            } catch (InvalidMoveException e) {
                thrown = true;
            }
            check("GridMap throws InvalidMoveException for a move " + bad[i], thrown, "");
        }
        check("InvalidMoveException is a checked exception",
                Exception.class.isAssignableFrom(InvalidMoveException.class)
                        && !RuntimeException.class.isAssignableFrom(InvalidMoveException.class), "");
    }

    private static void testScoreOverloads() {
        ScoreManager score = new ScoreManager();
        score.addPoints(100);
        score.addPoints(20, true);
        check("ScoreManager.addPoints is overloaded (plain and bonus)", score.getPoints() == 120 && score.getBonusPoints() == 20,
                score.getResults());
    }

    private static void testResidentTypes() {
        check("Resident is abstract and has Child, Adult and SeniorCitizen subclasses",
                Modifier.isAbstract(Resident.class.getModifiers())
                        && Resident.class.isAssignableFrom(Child.class)
                        && Resident.class.isAssignableFrom(Adult.class)
                        && Resident.class.isAssignableFrom(SeniorCitizen.class), "");
        boolean ok = true;
        StringBuilder detail = new StringBuilder();
        for (int number = 1; number <= Level.count(); number++) {
            Level level = Level.of(number);
            List<Resident> people = level.buildMap().getResidents();
            boolean hasChild = people.stream().anyMatch(r -> r.getClass() == Child.class);
            boolean hasAdult = people.stream().anyMatch(r -> r.getClass() == Adult.class);
            boolean hasSenior = people.stream().anyMatch(r -> r.getClass() == SeniorCitizen.class);
            boolean moreThanNeeded = people.size() > level.getRescueTarget();
            boolean uniqueNames = people.stream().map(Resident::getName).distinct().count() == people.size();
            if (!(hasChild && hasAdult && hasSenior && moreThanNeeded && uniqueNames)) {
                ok = false;
                detail.append("level ").append(number).append(' ');
            }
        }
        check("Every level has children, adults and senior citizens, more people than the goal, and unique names",
                ok, detail.toString());
    }

    private static void testSpacesAndPoints() {
        Resident child = new Child("Test Child", false);
        Resident adult = new Adult("Test Adult", false);
        Resident senior = new SeniorCitizen("Test Senior", false);
        check("Child and adult need 1 space, a senior citizen needs 2",
                child.getEscortSpace() == 1 && adult.getEscortSpace() == 1 && senior.getEscortSpace() == 2, "");
        check("Points are 150 for a child, 100 for an adult and 200 for a senior citizen",
                child.getRescuePoints() == 150 && adult.getRescuePoints() == 100 && senior.getRescuePoints() == 200, "");

        Rescuer first = new Rescuer("T1");
        boolean childFirst = first.escort(child);
        boolean seniorAfterChild = first.escort(senior);
        boolean adultAfterChild = first.escort(adult);
        check("A rescuer with a child can add an adult but not a senior citizen",
                childFirst && !seniorAfterChild && adultAfterChild && first.getEscortSpaceLeft() == 0, "");
        Rescuer second = new Rescuer("T2");
        boolean seniorFirst = second.escort(new SeniorCitizen("Other Senior", false));
        boolean childAfterSenior = second.escort(new Child("Other Child", false));
        check("A senior citizen fills both spaces",
                seniorFirst && !childAfterSenior && second.getEscortSpaceLeft() == 0
                        && second.getNoRoomMessage(new Child("X", false)).contains("free space"), "");

        // Level 1: R1 fetches the senior citizen at (0,3) and walks past a waiting child at (4,1) to the safe zone.
        GameController game = new GameController(1);
        String[] route = {"R1 move 2 3", "R1 move 1 3", "R1 move 0 3", "R1 move 0 2", "R1 move 0 1", "R1 move 1 1",
            "R1 move 2 1", "R1 move 3 1", "R1 move 4 1", "R1 move 5 1", "R1 move 6 1"};
        String pickedUp = "";
        String noRoom = "";
        for (int i = 0; i < route.length; i++) {
            TurnResult result = game.takeTurn(toAction(game, route[i]));
            if (i == 2) {
                pickedUp = result.getMessage();
            }
            if (i == 8) {
                noRoom = result.getMessage();
            }
        }
        check("Walking onto a senior citizen picks them up", pickedUp.contains("(senior citizen) joins R1"), pickedUp);
        check("A full rescuer is told why a waiting child cannot join", noRoom.contains("free space"), noRoom);
        check("Rescuing the senior citizen on level 1 scores 200 points",
                game.getMap().countRescued() == 1 && game.getScoreManager().getPoints() == 200,
                game.getMap().countRescued() + " rescued, " + game.getScoreManager().getPoints() + " points");

        String people = runConsole(new String[] {"people", "quit"});
        check("Console 'people' command lists every resident with their type and needs",
                people.contains("Lolo Ben (senior citizen)") && people.contains("(child)") && people.contains("(adult)")
                        && people.contains("2 spaces") && people.contains("200 points"), tail(people, 8));
    }

    private static void testLevelSettings() {
        int[][] expected = {{3, 20, 2}, {4, 25, 3}, {6, 25, 4}};
        boolean ok = Level.count() == 3;
        for (int i = 0; i < expected.length && ok; i++) {
            Level level = Level.of(i + 1);
            ok = level.getRescueTarget() == expected[i][0] && level.getTurnLimit() == expected[i][1]
                    && level.getDangerPerTurn() == expected[i][2]
                    && level.buildMap().getResidents().size() >= level.getRescueTarget();
        }
        check("Levels match the proposal (targets 3/4/6, turns 20/25/25, danger +2/+3/+4)", ok, "");
    }

    private static void testRescueModes() {
        GameController standard = new GameController(1);
        GameController full = new GameController(1, true);
        check("Standard mode keeps the original level 1 goal, turns and flood settings",
                standard.getRescueTarget() == 3 && standard.getTurnLimit() == 20
                        && standard.getFloodSystem().getDangerPerTurn() == 2
                        && standard.getFloodSystem().getTurnsUntilNextRise() == 5, "");
        check("Full Rescue mode targets every level 1 resident and grants its extra turn budget",
                full.getRescueTarget() == 5 && full.getTurnLimit() == 44, "");
        check("Full Rescue mode starts with slower danger and flood escalation",
                full.getFloodSystem().getDangerPerTurn() == 1
                        && full.getFloodSystem().getTurnsUntilNextRise() == 8, "");
        String partial = play(full, LEVEL_1);
        check("Full Rescue mode does not end when the standard target is reached",
                partial == null && full.getState() == GameState.PLAYING
                        && full.getMap().countRescued() == 3 && full.getRescueTarget() == 5,
                partial == null ? full.getState().toString() : partial);
        GameController fullClear = new GameController(1, true);
        String fullRouteProblem = play(fullClear, LEVEL_1_FULL_RESCUE);
        check("Full Rescue mode can save all five residents in Level 1 with a valid route",
                fullRouteProblem == null && fullClear.getState() == GameState.WON
                        && fullClear.getMap().countRescued() == 5 && fullClear.getTurn() == 40,
                fullRouteProblem == null ? fullClear.getEndMessage() : fullRouteProblem);
        full.restartLevel();
        check("Restart preserves Full Rescue mode", full.isFullRescueMode() && full.getRescueTarget() == 5, "");
        check("Next level preserves Full Rescue mode and uses that level's full population",
                full.nextLevel() && full.isFullRescueMode() && full.getRescueTarget() == 6
                        && full.getTurnLimit() == 49, "");
    }

    private static void testEncapsulationByReflection() throws IOException, URISyntaxException, ClassNotFoundException {
        Path root = Path.of(GameController.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        int classes = 0;
        StringBuilder bad = new StringBuilder();
        try (Stream<Path> files = Files.walk(root)) {
            for (Path file : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".class"))::iterator) {
                String name = root.relativize(file).toString().replace('/', '.').replace('\\', '.');
                name = name.substring(0, name.length() - ".class".length());
                if (name.equals("SelfCheck") || name.startsWith("SelfCheck$")) {
                    continue;
                }
                Class<?> type = Class.forName(name, false, SelfCheck.class.getClassLoader());
                classes++;
                for (Field field : type.getDeclaredFields()) {
                    if (!field.isSynthetic() && !field.isEnumConstant() && !Modifier.isPrivate(field.getModifiers())) {
                        bad.append(type.getName()).append('.').append(field.getName()).append(' ');
                    }
                }
            }
        }
        check("Every field in " + classes + " classes is private", bad.length() == 0, "not private: " + bad);
    }

    private static void testSourceRules() throws IOException {
        Path sources = Path.of("src/main/java");
        String javafxInModel = scan(sources.resolve("model"), "javafx");
        String javafxInGame = scan(sources.resolve("game"), "javafx");
        String javafxInConsole = scan(sources.resolve("ui/ConsoleUI.java"), "javafx");
        check("model package has no JavaFX imports", javafxInModel.isEmpty(), javafxInModel);
        check("game package has no JavaFX imports", javafxInGame.isEmpty(), javafxInGame);
        check("ConsoleUI has no JavaFX imports", javafxInConsole.isEmpty(), javafxInConsole);
        String instanceOf = scan(sources.resolve("model"), "instanceof") + scan(sources.resolve("game"), "instanceof")
                + scan(sources.resolve("ui"), "instanceof");
        check("No instanceof type checks in model, game or ui", instanceOf.isEmpty(), instanceOf);
        String uiRules = scan(sources.resolve("ui"), "getFloodSystem().raiseDanger");
        check("ui never changes the danger meter itself", uiRules.isEmpty(), uiRules);

        boolean abstractOk = Modifier.isAbstract(RescueEquipment.class.getModifiers())
                && Modifier.isAbstract(model.Obstacle.class.getModifiers());
        check("RescueEquipment and Obstacle are abstract", abstractOk, "");
        List<Class<?>> equipment = List.of(model.RescueLadder.class, model.RescueRope.class, model.RescueBoat.class,
                model.SandbagBarrier.class);
        boolean inherits = equipment.stream().allMatch(RescueEquipment.class::isAssignableFrom)
                && Stream.of(model.Debris.class, model.DeepWater.class, model.DamagedBridge.class)
                        .allMatch(model.Obstacle.class::isAssignableFrom);
        check("Equipment and obstacle classes extend their abstract parents", inherits, "");
    }

    private static void testConsoleGame() {
        String[] commands = {
            "who 2", "clear 5 3", "move 5 3", "move 6 3", "move 7 3", "move 6 3", "move 5 3",
            "move 5 2", "move 5 1", "move 6 1", "who 1", "ladder 3 2", "move 2 1", "move 3 1",
            "move 4 1", "move 5 1", "move 5 0", "move 6 0", "quit",
        };
        String output = runConsole(commands);
        check("Console mode plays level 1 to a win from typed commands", output.contains("LEVEL COMPLETE"),
                "last lines: " + tail(output, 6));
        String help = runConsole(new String[] {"help", "nonsense", "move", "move a b", "who 9", "quit"});
        check("Console mode shows help and handles bad input without crashing",
                help.contains("HOW TO PLAY") && help.contains("I do not know") && help.contains("Please give a tile")
                        && help.contains("The tile must be two numbers") && help.contains("Use 'who 1'"), tail(help, 6));
    }

    // ---- helpers ----

    /** Runs a script. Returns null if every step was accepted, otherwise a description of the failing step. */
    private static String play(GameController game, String[] script) {
        for (String step : script) {
            TurnResult result = game.takeTurn(toAction(game, step));
            if (!result.isAccepted()) {
                return "step '" + step + "' (turn " + game.getTurn() + "): " + result.getMessage();
            }
        }
        return null;
    }

    private static Action toAction(GameController game, String step) {
        String[] part = step.toLowerCase(Locale.ROOT).split(" ");
        int rescuer = Integer.parseInt(part[0].substring(1)) - 1;
        int x = Integer.parseInt(part[2]);
        int y = Integer.parseInt(part[3]);
        if (part[1].equals("move")) {
            return new MoveAction(rescuer, x, y);
        }
        if (part[1].equals("clear")) {
            return new ClearDebrisAction(rescuer, x, y);
        }
        for (RescueEquipment tool : game.getEquipmentList()) {
            if (tool.getName().toLowerCase(Locale.ROOT).contains(part[1])) {
                return new DeployAction(rescuer, tool.getName(), x, y);
            }
        }
        throw new IllegalArgumentException("Unknown step: " + step);
    }

    private static String runConsole(String[] commands) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        String input = String.join("\n", commands) + "\n";
        ConsoleUI ui = new ConsoleUI(new GameController(1),
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8));
        ui.run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static String scan(Path path, String word) throws IOException {
        StringBuilder found = new StringBuilder();
        try (Stream<Path> files = Files.walk(path)) {
            for (Path file : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".java"))::iterator) {
                for (String line : Files.readAllLines(file)) {
                    String code = line.trim();
                    boolean comment = code.startsWith("//") || code.startsWith("*") || code.startsWith("/*");
                    if (!comment && code.contains(word)) {
                        found.append(file.getFileName()).append(": ").append(code).append("; ");
                    }
                }
            }
        }
        return found.toString();
    }

    private static String tail(String text, int lines) {
        String[] all = text.split("\n");
        StringBuilder sb = new StringBuilder();
        for (int i = Math.max(0, all.length - lines); i < all.length; i++) {
            sb.append(all[i]).append(" / ");
        }
        return sb.toString();
    }

    private static void check(String name, boolean condition, String detail) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name + (detail.isEmpty() ? "" : "  -> " + detail));
        }
    }
}
