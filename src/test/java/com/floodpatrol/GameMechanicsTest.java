package com.floodpatrol;

import com.floodpatrol.game.ActionResult;
import com.floodpatrol.game.GameController;
import com.floodpatrol.game.MissionStatus;
import com.floodpatrol.model.Direction;
import com.floodpatrol.model.Position;
import com.floodpatrol.model.Resident;
import com.floodpatrol.model.TerrainType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameMechanicsTest {
    private GameController controller;

    @BeforeEach
    void setUp() {
        controller = new GameController();
    }

    @Test
    void singleRescuerStartsInsideEvacSafeAndBoardsMooredBoatAtExit() {
        assertEquals(1, controller.getMap().getRescuers().size());
        Position start = controller.getActiveRescuer().getPosition();
        assertEquals(new Position(4, 1), start);
        assertEquals(TerrainType.EVACUATION_CENTER, controller.getMap().getTile(start).getTerrain());
        assertFalse(controller.getActiveRescuer().isInBoat());

        ActionResult boardStep = controller.moveActiveRescuer(Direction.RIGHT);
        assertTrue(boardStep.isSuccess());
        assertEquals(new Position(4, 2), controller.getActiveRescuer().getPosition());
        assertTrue(controller.getActiveRescuer().isInBoat());
        assertEquals(2, controller.getActiveRescuer().getMaxCapacity());
    }

    @Test
    void allVictimsAcrossAllLevelsStartOnRooftops() {
        for (int lvl = 1; lvl <= 3; lvl++) {
            controller.startLevel(lvl);
            for (Resident r : controller.getMap().getResidents()) {
                assertTrue(r.isOnRooftop(), "Resident " + r.getName() + " in level " + lvl + " must be on a rooftop");
            }
        }
    }

    @Test
    void permanentRescueLadderHasUnlimitedUsesAndExtractsTwoVictimsOntoBoat() {
        controller.moveActiveRescuer(Direction.RIGHT);
        controller.moveActiveRescuer(Direction.RIGHT);
        controller.moveActiveRescuer(Direction.UP);

        ActionResult firstExtract = controller.deployEquipment("LADDER", new Position(2, 3));
        assertTrue(firstExtract.isSuccess());
        assertEquals(1, controller.getActiveRescuer().getEscortedCount());
        assertTrue(controller.getInventory().hasAvailable("LADDER"));

        controller.moveActiveRescuer(Direction.DOWN);
        controller.moveActiveRescuer(Direction.RIGHT);
        controller.moveActiveRescuer(Direction.RIGHT);
        assertTrue(controller.deployEquipment("CLEARING_TOOL", new Position(4, 6)).isSuccess());
        controller.moveActiveRescuer(Direction.RIGHT);
        controller.moveActiveRescuer(Direction.RIGHT);
        controller.moveActiveRescuer(Direction.UP);

        ActionResult secondExtract = controller.deployEquipment("LADDER", new Position(2, 7));
        assertTrue(secondExtract.isSuccess());
        assertEquals(2, controller.getActiveRescuer().getEscortedCount());
        assertTrue(controller.getInventory().hasAvailable("LADDER"));
    }

    @Test
    void floodedLawnBlocksMovementWithoutConsumingTurn() {
        controller.moveActiveRescuer(Direction.RIGHT);
        int turnsBefore = controller.getTurnsUsed();
        int dangerBefore = controller.getFloodSystem().getDangerMeter();

        ActionResult res = controller.moveActiveRescuer(Direction.UP);
        assertFalse(res.isSuccess());
        assertEquals(turnsBefore, controller.getTurnsUsed());
        assertEquals(dangerBefore, controller.getFloodSystem().getDangerMeter());
    }

    @Test
    void ropeRepairsDamagedBridge() {
        controller.startLevel(2);
        controller.moveActiveRescuer(Direction.RIGHT);
        controller.moveActiveRescuer(Direction.RIGHT);
        controller.moveActiveRescuer(Direction.RIGHT);

        ActionResult blocked = controller.moveActiveRescuer(Direction.RIGHT);
        assertFalse(blocked.isSuccess());

        ActionResult rope = controller.deployEquipment("ROPE", new Position(3, 5));
        assertTrue(rope.isSuccess());

        ActionResult cross = controller.moveActiveRescuer(Direction.RIGHT);
        assertTrue(cross.isSuccess());
    }

    @Test
    void runningOutOfTurnsCausesFailureAndRetryResetsLevel() {
        int limit = controller.getCurrentLevel().getTurnLimit();
        for (int i = 0; i < limit; i++) {
            controller.endTurnWithoutAction();
        }
        assertEquals(MissionStatus.FAILED_TURNS, controller.getMissionStatus());

        controller.retryCurrentLevel();
        assertEquals(MissionStatus.IN_PROGRESS, controller.getMissionStatus());
        assertEquals(0, controller.getTurnsUsed());
        assertEquals(0, controller.getFloodSystem().getDangerMeter());
    }

    @Test
    void reachingDanger100CausesFailure() {
        controller.getFloodSystem().increaseDanger(99);
        controller.endTurnWithoutAction();
        assertEquals(MissionStatus.FAILED_DANGER, controller.getMissionStatus());
    }
}
