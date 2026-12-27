package com.floodpatrol.model;

import java.util.List;

public final class LevelFactory {
    private LevelFactory() {
    }

    public static Level createLevel(int levelNumber) {
        return switch (levelNumber) {
            case 1 -> createLevelOne();
            case 2 -> createLevelTwo();
            case 3 -> createLevelThree();
            default -> throw new IllegalArgumentException("Unsupported level number: " + levelNumber);
        };
    }

    private static Level createLevelOne() {
        GridMap map = new GridMap(10, 14);
        paintRoadRow(map, 4, 2, 12);
        paintRoadRow(map, 7, 3, 12);
        paintRoadCol(map, 3, 3, 7);
        paintRoadCol(map, 9, 3, 7);
        map.getTile(3, 7).setTerrain(TerrainType.ROAD);
        map.getTile(3, 11).setTerrain(TerrainType.ROAD);
        map.getTile(7, 6).setTerrain(TerrainType.ROAD);

        placeHouse(map, 1, 2, 2, 2, 0);
        placeHouse(map, 1, 6, 2, 3, 1);
        placeHouse(map, 1, 10, 2, 2, 2);
        placeHouse(map, 5, 5, 2, 3, 0);
        placeHouse(map, 8, 5, 2, 3, 1);

        map.getTile(4, 0).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(4, 1).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(5, 0).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(5, 1).setTerrain(TerrainType.EVACUATION_CENTER);

        map.getTile(4, 6).setObstacle(new Debris("Fallen Acacia Branch"));
        map.addBonusObjectivePosition(new Position(4, 6));

        map.getTile(4, 2).setHasParkedBoat(true);

        map.addRescuer(new Rescuer("R1", "Officer Cruz", new Position(4, 1)));

        map.addResident(new Resident("RES-1", "Kuya Ben", new Position(2, 3), true));
        map.addResident(new Resident("RES-2", "Aling Rosa", new Position(2, 7), true));
        map.addResident(new Resident("RES-3", "Mang Tonyo", new Position(6, 6), true));
        map.addResident(new Resident("RES-4", "Liza Santos", new Position(2, 11), true));

        Inventory inventory = new Inventory();
        inventory.registerPermanentEquipment(new RescueLadder());
        inventory.registerEquipment(new RescueBoat(), 0);
        inventory.registerEquipment(new ClearingTool(), 2);
        inventory.registerEquipment(new RescueRope(), 0);

        List<FloodStage> stages = List.of(
                new FloodStage(
                        12,
                        "Drainage surge sweeps across East Barangay Street!",
                        List.of(new Position(7, 10), new Position(7, 11), new Position(7, 12)),
                        false
                ),
                new FloodStage(
                        24,
                        "Heavy runoff surges down Main East Avenue!",
                        List.of(new Position(4, 8), new Position(4, 9), new Position(4, 10)),
                        false
                )
        );

        return new Level(
                1,
                "Level 1: Barangay Street",
                "Hard",
                "Floodwaters have submerged Barangay San Isidro, stranding four residents on separate house rooftops. Navigate the flooded street grid, clear debris, and ferry everyone to EVAC SAFE before turns run out.",
                "Extract all 4 rooftop residents to EVAC SAFE within 47 turns.",
                "",
                4,
                47,
                2,
                100,
                map,
                inventory,
                stages
        );
    }

    private static Level createLevelTwo() {
        GridMap map = new GridMap(11, 16);
        paintRoadRow(map, 3, 2, 14);
        paintRoadCol(map, 2, 3, 9);
        paintRoadRow(map, 6, 2, 4);
        paintRoadRow(map, 9, 2, 4);
        paintRoadCol(map, 9, 3, 9);
        paintRoadRow(map, 6, 8, 14);
        paintRoadRow(map, 9, 9, 14);

        for (int r = 0; r < 11; r++) {
            for (int c = 5; c <= 7; c++) {
                map.getTile(r, c).setTerrain(TerrainType.WATER_CHANNEL);
                map.getTile(r, c).setFlooded(true);
                map.getTile(r, c).setObstacle(new DeepWater());
            }
        }

        map.getTile(3, 5).setTerrain(TerrainType.ROAD);
        map.getTile(3, 5).setObstacle(new DamagedBridge());
        map.getTile(3, 6).setTerrain(TerrainType.ROAD);
        map.getTile(3, 6).setObstacle(null);
        map.getTile(3, 7).setTerrain(TerrainType.ROAD);
        map.getTile(3, 7).setObstacle(null);
        map.addBonusObjectivePosition(new Position(3, 5));

        map.getTile(6, 4).setTerrain(TerrainType.RIVER_BANK);
        map.getTile(6, 8).setTerrain(TerrainType.RIVER_BANK);
        map.getTile(9, 4).setTerrain(TerrainType.RIVER_BANK);

        placeHouse(map, 1, 3, 2, 2, 1);
        placeHouse(map, 7, 3, 2, 2, 2);
        placeHouse(map, 1, 10, 2, 3, 0);
        placeHouse(map, 4, 12, 2, 3, 1);
        placeHouse(map, 7, 11, 2, 3, 2);

        map.getTile(3, 0).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(3, 1).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(4, 0).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(4, 1).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(5, 0).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(5, 1).setTerrain(TerrainType.EVACUATION_CENTER);

        map.getTile(3, 11).setObstacle(new Debris("Collapsed Tin Roof"));
        map.getTile(3, 2).setHasParkedBoat(true);

        map.addRescuer(new Rescuer("R1", "Officer Cruz", new Position(3, 1)));

        map.addResident(new Resident("RES-1", "Ate Carla", new Position(2, 3), true));
        map.addResident(new Resident("RES-2", "Nanay Belen", new Position(8, 4), true));
        map.addResident(new Resident("RES-3", "Tatay Berto", new Position(2, 10), true));
        map.addResident(new Resident("RES-4", "Mara Dizon", new Position(5, 13), true));
        map.addResident(new Resident("RES-5", "Jomar Perez", new Position(8, 11), true));

        Inventory inventory = new Inventory();
        inventory.registerPermanentEquipment(new RescueLadder());
        inventory.registerEquipment(new RescueBoat(), 0);
        inventory.registerEquipment(new RescueRope(), 1);
        inventory.registerEquipment(new ClearingTool(), 2);

        List<FloodStage> stages = List.of(
                new FloodStage(
                        14,
                        "River overflow surges onto South West Bank!",
                        List.of(new Position(9, 2), new Position(9, 3), new Position(9, 4)),
                        false
                ),
                new FloodStage(
                        28,
                        "Flash surge sweeps East Riverside Avenue!",
                        List.of(new Position(6, 12), new Position(6, 13), new Position(6, 14)),
                        false
                )
        );

        return new Level(
                2,
                "Level 2: Riverside Homes",
                "Expert",
                "A swollen river channel splits the West and East neighborhoods, stranding five residents on rooftops across both banks. Coordinate bridge crossings and boat runs to evacuate everyone in time.",
                "Extract all 5 rooftop residents to EVAC SAFE within 74 turns.",
                "",
                5,
                74,
                1,
                200,
                map,
                inventory,
                stages
        );
    }

    private static Level createLevelThree() {
        GridMap map = new GridMap(12, 18);
        paintRoadRow(map, 2, 2, 16);
        paintRoadCol(map, 2, 2, 9);
        paintRoadRow(map, 5, 2, 4);
        paintRoadRow(map, 5, 8, 16);
        paintRoadRow(map, 9, 2, 16);
        paintRoadCol(map, 11, 2, 9);
        paintRoadCol(map, 16, 2, 9);

        for (int r = 3; r <= 8; r++) {
            for (int c = 5; c <= 7; c++) {
                map.getTile(r, c).setTerrain(TerrainType.WATER_CHANNEL);
                map.getTile(r, c).setFlooded(true);
                map.getTile(r, c).setObstacle(new DeepWater());
            }
        }
        map.getTile(5, 4).setTerrain(TerrainType.RIVER_BANK);
        map.getTile(5, 8).setTerrain(TerrainType.RIVER_BANK);

        placeHouse(map, 0, 3, 2, 2, 0);
        placeHouse(map, 0, 10, 2, 3, 1);
        placeHouse(map, 6, 3, 2, 2, 2);
        placeHouse(map, 10, 5, 2, 3, 0);
        placeHouse(map, 6, 12, 2, 3, 1);
        placeHouse(map, 10, 12, 2, 3, 2);

        map.getTile(2, 0).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(2, 1).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(3, 0).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(3, 1).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(4, 0).setTerrain(TerrainType.EVACUATION_CENTER);
        map.getTile(4, 1).setTerrain(TerrainType.EVACUATION_CENTER);

        map.getTile(2, 3).setObstacle(new Debris("Toppled Electric Post"));
        map.getTile(2, 5).setObstacle(new DamagedBridge());
        map.getTile(9, 8).setObstacle(new Debris("Concrete Wall Rubble"));
        map.addBonusObjectivePosition(new Position(2, 5));

        map.getTile(3, 2).setHasParkedBoat(true);

        map.addRescuer(new Rescuer("R1", "Officer Cruz", new Position(2, 1)));

        map.addResident(new Resident("RES-1", "Lolo Berto", new Position(1, 4), true));
        map.addResident(new Resident("RES-2", "Rina Lim", new Position(6, 3), true));
        map.addResident(new Resident("RES-3", "Aling Nena", new Position(7, 3), true));
        map.addResident(new Resident("RES-4", "Paolo Garcia", new Position(1, 11), true));
        map.addResident(new Resident("RES-5", "Mia Torres", new Position(6, 12), true));
        map.addResident(new Resident("RES-6", "Dante Cruz", new Position(10, 13), true));

        Inventory inventory = new Inventory();
        inventory.registerPermanentEquipment(new RescueLadder());
        inventory.registerEquipment(new RescueBoat(), 0);
        inventory.registerEquipment(new RescueRope(), 1);
        inventory.registerEquipment(new ClearingTool(), 2);

        List<FloodStage> stages = List.of(
                new FloodStage(
                        15,
                        "Typhoon surge sweeps South Avenue!",
                        List.of(new Position(9, 4), new Position(9, 5), new Position(9, 6)),
                        false
                ),
                new FloodStage(
                        30,
                        "Severe flash surge hits East Crossway!",
                        List.of(new Position(5, 14), new Position(5, 15), new Position(5, 16)),
                        false
                )
        );

        return new Level(
                3,
                "Level 3: Typhoon Peak",
                "Master",
                "The typhoon eye wall batters the barangay, isolating six residents on rooftops across both sides of the river basin. Plan every trip carefully so neither the clock nor the Danger Meter runs out.",
                "Extract all 6 rooftop residents to EVAC SAFE within 78 turns.",
                "",
                6,
                78,
                1,
                300,
                map,
                inventory,
                stages
        );
    }

    private static void paintRoadRow(GridMap map, int row, int startCol, int endCol) {
        for (int c = startCol; c <= endCol; c++) {
            map.getTile(row, c).setTerrain(TerrainType.ROAD);
        }
    }

    private static void paintRoadCol(GridMap map, int col, int startRow, int endRow) {
        for (int r = startRow; r <= endRow; r++) {
            map.getTile(r, col).setTerrain(TerrainType.ROAD);
        }
    }

    private static void placeHouse(GridMap map, int topRow, int leftCol, int height, int width, int variant) {
        for (int r = topRow; r < topRow + height; r++) {
            for (int c = leftCol; c < leftCol + width; c++) {
                MapTile tile = map.getTile(r, c);
                tile.setTerrain(r == topRow ? TerrainType.HOUSE_ROOF : TerrainType.HOUSE_FOUNDATION);
                tile.setHouseVariant(variant);
            }
        }
    }
}
