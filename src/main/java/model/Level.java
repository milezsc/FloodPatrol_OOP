package model;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Defines one level: the starting map, the rescue goal, the turn limit, the starting tools and the difficulty.
 *
 * Map letters:
 *   0 to 9  dry ground (the digit is the elevation: the tile floods when the water level climbs above it)
 *   a to j  dry ground with a waiting resident (a = elevation 0, b = 1, ... j = 9)
 *   S safe zone      # wall            ~ floodwater      W deep water
 *   X damaged bridge D debris (1 hit)  B big debris (2 hits)
 *   H house with a resident on the roof
 *   r rescuer (named R1, R2 ... in reading order)
 *
 * Who the residents are: each level has a string of letters, one for each resident in reading order
 * (left to right, top to bottom, roof residents included). C = child, A = adult, S = senior citizen.
 * Example: "ACS" means the first resident is an adult, the second is a child and the third is a senior citizen.
 * Every level has more residents on the map than it asks you to rescue, so the player can choose.
 */
public class Level {
    private static final int LEVEL_COUNT = 3;
    private static final String[] CHILD_NAMES = {"Mika", "Jun", "Bea", "Nico", "Ana"};
    private static final String[] ADULT_NAMES = {"Ramon", "Liza", "Carlo", "Nena", "Edwin", "Joy"};
    private static final String[] SENIOR_NAMES = {"Lolo Ben", "Lola Rosa", "Lola Ising", "Lolo Pedro"};

    private final int number;
    private final String name;
    private final int rescueTarget;
    private final int turnLimit;
    private final int dangerPerTurn;
    private final int riseInterval;
    private final Map<String, Integer> startingItems;
    private final String residentTypes;
    private final String[] layout;

    private Level(int number, String name, int rescueTarget, int turnLimit, int dangerPerTurn, int riseInterval,
                  Map<String, Integer> startingItems, String residentTypes, String... layout) {
        this.number = number;
        this.name = name;
        this.rescueTarget = rescueTarget;
        this.turnLimit = turnLimit;
        this.dangerPerTurn = dangerPerTurn;
        this.riseInterval = riseInterval;
        this.startingItems = startingItems;
        this.residentTypes = residentTypes;
        this.layout = layout;
    }

    public static int count() {
        return LEVEL_COUNT;
    }

    public static Level of(int number) {
        switch (number) {
            case 1:
                // 5 residents: adult, child, adult (roof), senior citizen, child
                return new Level(1, "Barangay Street", 3, 20, 2, 5, items(3, 4, 2, 3, 6), "ACASC",
                        "4e4444SS",
                        "4444e4SS",
                        "44rH4r##",
                        "c2222D2c");
            case 2:
                // 6 residents: senior citizen, child (roof), adult, child, adult, child
                return new Level(2, "Riverside Homes", 4, 25, 3, 4, items(3, 4, 1, 2, 5), "SCACAC",
                        "SS44W444f",
                        "SS44WH444",
                        "444rXDe44",
                        "44r4W4444",
                        "f4b4Wb444");
            case 3:
                // 8 residents: senior, child (roof), adult (roof), adult, child, child, adult, senior
                return new Level(3, "Typhoon Peak", 6, 25, 4, 3, items(2, 3, 1, 2, 3), "SCAACCAS",
                        "g4444444WWW",
                        "444HBH44WWW",
                        "44b4SS44WWf",
                        "44brSSr4WWf",
                        "11222444WWW",
                        "0112234gWWW");
            default:
                throw new IllegalArgumentException("There is no level " + number);
        }
    }

    private static Map<String, Integer> items(int ladders, int ropes, int boats, int clearingTools, int sandbags) {
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put(new RescueLadder().getName(), ladders);
        items.put(new RescueRope().getName(), ropes);
        items.put(new RescueBoat().getName(), boats);
        items.put(Inventory.clearingToolsName(), clearingTools);
        items.put(new SandbagBarrier().getName(), sandbags);
        return items;
    }

    public int getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    public int getRescueTarget() {
        return rescueTarget;
    }

    public int getTurnLimit() {
        return turnLimit;
    }

    /** Full-rescue challenge starts with a larger planning window than the standard triage mode. */
    public int getTurnLimit(boolean fullRescue) {
        return turnLimit + (fullRescue ? 24 : 0);
    }

    public int getDangerPerTurn() {
        return dangerPerTurn;
    }

    public int getRiseInterval() {
        return riseInterval;
    }

    public Map<String, Integer> getStartingItems() {
        return new LinkedHashMap<>(startingItems);
    }

    public Inventory createInventory() {
        return new Inventory(startingItems);
    }

    public FloodSystem createFloodSystem() {
        return new FloodSystem(dangerPerTurn, riseInterval);
    }

    /** Full-rescue mode slows the escalation so its larger objective has a fair chance. */
    public FloodSystem createFloodSystem(boolean fullRescue) {
        return fullRescue ? new FloodSystem(1, riseInterval + 3) : createFloodSystem();
    }

    /** Builds a fresh map from the layout text. */
    public GridMap buildMap() {
        int height = layout.length;
        int width = layout[0].length();
        GridMap map = new GridMap(width, height);
        int rescuerCount = 0;
        int residentCount = 0;
        Map<Character, Integer> usedNames = new HashMap<>();
        for (int y = 0; y < height; y++) {
            if (layout[y].length() != width) {
                throw new IllegalStateException("Level " + number + " row " + y + " has the wrong length");
            }
            for (int x = 0; x < width; x++) {
                char symbol = layout[y].charAt(x);
                map.setTile(x, y, createTile(symbol, x, y));
                if (symbol == 'r') {
                    map.addRescuer(new Rescuer("R" + (++rescuerCount)), x, y);
                } else if (symbol == 'H') {
                    map.addResident(createResident(++residentCount, true, usedNames), x, y);
                } else if (symbol >= 'a' && symbol <= 'j') {
                    map.addResident(createResident(++residentCount, false, usedNames), x, y);
                }
            }
        }
        if (residentCount != residentTypes.length()) {
            throw new IllegalStateException("Level " + number + " lists " + residentTypes.length()
                    + " resident types but the map has " + residentCount + " residents");
        }
        return map;
    }

    /** Makes the resident with this position in reading order (1 is the first). The type letter picks the class. */
    private Resident createResident(int position, boolean onRoof, Map<Character, Integer> usedNames) {
        char type = position <= residentTypes.length() ? residentTypes.charAt(position - 1) : 'A';
        int used = usedNames.merge(type, 1, Integer::sum) - 1;
        switch (type) {
            case 'C':
                return new Child(CHILD_NAMES[used % CHILD_NAMES.length], onRoof);
            case 'A':
                return new Adult(ADULT_NAMES[used % ADULT_NAMES.length], onRoof);
            case 'S':
                return new SeniorCitizen(SENIOR_NAMES[used % SENIOR_NAMES.length], onRoof);
            default:
                throw new IllegalArgumentException("Unknown resident type '" + type + "'. Use C, A or S.");
        }
    }

    private MapTile createTile(char symbol, int x, int y) {
        if (symbol >= '0' && symbol <= '9') {
            return new MapTile(x, y, TileState.SAFE, symbol - '0');
        }
        if (symbol >= 'a' && symbol <= 'j') {
            return new MapTile(x, y, TileState.SAFE, symbol - 'a');
        }
        MapTile tile;
        switch (symbol) {
            case 'S':
                tile = new MapTile(x, y, TileState.SAFE, 99);
                tile.setSafeZone(true);
                return tile;
            case '#':
                return new MapTile(x, y, TileState.BLOCKED, 99);
            case '~':
                return new MapTile(x, y, TileState.FLOODED, -1);
            case 'W':
                tile = new MapTile(x, y, TileState.FLOODED, -1);
                tile.setObstacle(new DeepWater(3));
                return tile;
            case 'X':
                tile = new MapTile(x, y, TileState.SAFE, 99);
                tile.setObstacle(new DamagedBridge(2));
                return tile;
            case 'D':
                tile = new MapTile(x, y, TileState.SAFE, 4);
                tile.setObstacle(new Debris(1));
                return tile;
            case 'B':
                tile = new MapTile(x, y, TileState.SAFE, 4);
                tile.setObstacle(new Debris(2));
                return tile;
            case 'H':
                return new MapTile(x, y, TileState.BLOCKED, 2);
            case 'r':
                return new MapTile(x, y, TileState.SAFE, 9);
            default:
                throw new IllegalArgumentException("Unknown map symbol '" + symbol + "'");
        }
    }
}
