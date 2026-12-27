package com.floodpatrol;

import com.floodpatrol.model.FloodStage;
import com.floodpatrol.model.FloodSystem;
import com.floodpatrol.model.GridMap;
import com.floodpatrol.model.Position;
import com.floodpatrol.model.Resident;
import com.floodpatrol.model.TerrainType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FloodSystemTest {

    @Test
    void dangerIncreasesPerTurnAndTriggersPenaltyWhenSurgeReachesStreetResident() {
        GridMap map = new GridMap(5, 5);
        Position streetPos = new Position(2, 2);
        map.getTile(streetPos).setTerrain(TerrainType.ROAD);

        Resident resident = new Resident("R-1", "Test Resident", streetPos, false);
        map.addResident(resident);

        FloodStage stage = new FloodStage(2, "Street surge", List.of(streetPos), false);
        FloodSystem system = new FloodSystem(0, 3, List.of(stage));
        system.initializeWarnings(map);

        assertTrue(map.getTile(streetPos).isFloodWarning());

        system.advanceTurn(1, map);
        assertEquals(3, system.getDangerMeter());
        assertFalse(map.getTile(streetPos).isSurgeFlooded());

        system.advanceTurn(2, map);
        assertTrue(map.getTile(streetPos).isSurgeFlooded());
        assertEquals(16, system.getDangerMeter());

        system.advanceTurn(3, map);
        assertEquals(19, system.getDangerMeter());
    }
}
