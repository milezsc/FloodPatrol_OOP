package com.floodpatrol;

import com.floodpatrol.game.GameController;
import com.floodpatrol.game.MissionStatus;
import com.floodpatrol.model.Direction;
import com.floodpatrol.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LevelWalkthroughTest {

    @Test
    void levelOneOptimalFortySevenTurnWalkthroughSucceeds() {
        GameController gc = new GameController();
        gc.startLevel(1);

        assertEquals(4, gc.getCurrentLevel().getRequiredRescues());
        assertEquals(47, gc.getCurrentLevel().getTurnLimit());

        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.getActiveRescuer().isInBoat());

        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.deployEquipment("LADDER", new Position(2, 3)).isSuccess());
        assertEquals(1, gc.getActiveRescuer().getEscortedCount());

        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.deployEquipment("LADDER", new Position(6, 6)).isSuccess());
        assertEquals(2, gc.getActiveRescuer().getEscortedCount());

        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        assertEquals(2, gc.getMap().getEvacuatedCount());
        assertEquals(MissionStatus.IN_PROGRESS, gc.getMissionStatus());

        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.deployEquipment("CLEARING_TOOL", new Position(4, 6)).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.deployEquipment("LADDER", new Position(2, 7)).isSuccess());
        assertEquals(1, gc.getActiveRescuer().getEscortedCount());

        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.deployEquipment("LADDER", new Position(2, 11)).isSuccess());
        assertEquals(2, gc.getActiveRescuer().getEscortedCount());

        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        for (int i = 0; i < 10; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        }

        assertEquals(47, gc.getTurnsUsed());
        assertEquals(94, gc.getFloodSystem().getDangerMeter());
        assertEquals(4, gc.getMap().getEvacuatedCount());
        assertEquals(MissionStatus.VICTORY, gc.getMissionStatus());
    }

    @Test
    void levelTwoOptimalSeventyFourTurnWalkthroughSucceeds() {
        GameController gc = new GameController();
        gc.startLevel(2);

        assertEquals(5, gc.getCurrentLevel().getRequiredRescues());
        assertEquals(74, gc.getCurrentLevel().getTurnLimit());

        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.deployEquipment("LADDER", new Position(2, 3)).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        assertEquals(1, gc.getMap().getEvacuatedCount());

        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.deployEquipment("ROPE", new Position(3, 5)).isSuccess());
        for (int i = 0; i < 6; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        }
        assertTrue(gc.deployEquipment("LADDER", new Position(2, 10)).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        for (int i = 0; i < 6; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        }
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.deployEquipment("LADDER", new Position(8, 11)).isSuccess());
        assertEquals(2, gc.getActiveRescuer().getEscortedCount());

        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        for (int i = 0; i < 3; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        }
        for (int i = 0; i < 7; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        }
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        assertEquals(3, gc.getMap().getEvacuatedCount());

        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.deployEquipment("LADDER", new Position(8, 4)).isSuccess());

        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        for (int i = 0; i < 8; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        }
        assertTrue(gc.deployEquipment("LADDER", new Position(5, 13)).isSuccess());
        assertEquals(2, gc.getActiveRescuer().getEscortedCount());

        for (int i = 0; i < 11; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        }
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());

        assertEquals(74, gc.getTurnsUsed());
        assertEquals(5, gc.getMap().getEvacuatedCount());
        assertEquals(MissionStatus.VICTORY, gc.getMissionStatus());
    }

    @Test
    void levelThreeOptimalSeventyEightTurnWalkthroughSucceeds() {
        GameController gc = new GameController();
        gc.startLevel(3);

        assertEquals(6, gc.getCurrentLevel().getRequiredRescues());
        assertEquals(78, gc.getCurrentLevel().getTurnLimit());

        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.deployEquipment("CLEARING_TOOL", new Position(2, 3)).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.deployEquipment("LADDER", new Position(1, 4)).isSuccess());
        assertTrue(gc.deployEquipment("ROPE", new Position(2, 5)).isSuccess());
        for (int i = 0; i < 7; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        }
        assertTrue(gc.deployEquipment("LADDER", new Position(1, 11)).isSuccess());
        assertEquals(2, gc.getActiveRescuer().getEscortedCount());

        for (int i = 0; i < 9; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        }
        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        assertEquals(2, gc.getMap().getEvacuatedCount());

        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        assertTrue(gc.deployEquipment("LADDER", new Position(7, 3)).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.deployEquipment("LADDER", new Position(6, 3)).isSuccess());
        assertEquals(2, gc.getActiveRescuer().getEscortedCount());

        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        assertEquals(4, gc.getMap().getEvacuatedCount());

        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        for (int i = 0; i < 9; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        }
        for (int i = 0; i < 4; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.DOWN).isSuccess());
        }
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.RIGHT).isSuccess());
        assertTrue(gc.deployEquipment("LADDER", new Position(10, 13)).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        for (int i = 0; i < 3; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        }
        assertTrue(gc.deployEquipment("LADDER", new Position(6, 12)).isSuccess());
        assertEquals(2, gc.getActiveRescuer().getEscortedCount());

        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        for (int i = 0; i < 9; i++) {
            assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());
        }
        assertTrue(gc.moveActiveRescuer(Direction.UP).isSuccess());
        assertTrue(gc.moveActiveRescuer(Direction.LEFT).isSuccess());

        assertEquals(78, gc.getTurnsUsed());
        assertEquals(6, gc.getMap().getEvacuatedCount());
        assertEquals(MissionStatus.VICTORY, gc.getMissionStatus());
    }
}
