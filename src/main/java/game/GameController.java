package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.FloodSystem;
import model.GridMap;
import model.InvalidMoveException;
import model.Inventory;
import model.Level;
import model.Obstacle;
import model.RescueBoat;
import model.RescueEquipment;
import model.RescueLadder;
import model.RescueRope;
import model.Rescuer;
import model.Resident;
import model.SandbagBarrier;
import model.ScoreManager;

/**
 * Runs the game: turns, scoring calls, and the win and loss checks.
 * A turn is: the player's action, then the flood advances. A refused action does not use a turn.
 * Views register as GameListeners and never change the model themselves.
 */
public final class GameController {
    private static final int OBJECTIVE_POINTS = 50;
    private static final int UNUSED_TOOL_BONUS = 10;

    private final List<RescueEquipment> equipmentList = new ArrayList<>();
    private final List<GameListener> listeners = new ArrayList<>();
    private Level level;
    private GridMap map;
    private Inventory inventory;
    private FloodSystem floodSystem;
    private ScoreManager scoreManager;
    private GameState state;
    private int turn;
    private final boolean fullRescue;
    private String message = "";
    private String endMessage = "";

    /** Starts the standard triage mode, preserving the original constructor behavior. */
    public GameController(int levelNumber) {
        this(levelNumber, false);
    }

    /** Starts a level in standard mode or the optional full-rescue challenge. */
    public GameController(int levelNumber, boolean fullRescue) {
        this.fullRescue = fullRescue;
        equipmentList.add(new RescueLadder());
        equipmentList.add(new RescueRope());
        equipmentList.add(new RescueBoat());
        equipmentList.add(new SandbagBarrier());
        startLevel(levelNumber);
    }

    /** Resets everything and begins the given level. */
    public final void startLevel(int levelNumber) {
        level = Level.of(levelNumber);
        map = level.buildMap();
        inventory = level.createInventory();
        floodSystem = level.createFloodSystem(fullRescue);
        scoreManager = new ScoreManager();
        state = GameState.PLAYING;
        turn = 0;
        endMessage = "";
        message = "Level " + level.getNumber() + ": " + level.getName() + ". Rescue " + getRescueTarget()
                + " residents in " + getTurnLimit() + " turns" + (fullRescue ? " (Full Rescue mode)." : ".");
        publish(message);
    }

    public void restartLevel() {
        startLevel(level.getNumber());
    }

    /** Starts the next level. Returns false if this was the last level. */
    public boolean nextLevel() {
        if (level.getNumber() >= Level.count()) {
            return false;
        }
        startLevel(level.getNumber() + 1);
        return true;
    }

    /**
     * Plays one action. If the rules refuse it, nothing changes and the turn is not used.
     * Otherwise the turn counts, the win check runs, the flood advances, and the loss check runs.
     */
    public TurnResult takeTurn(Action action) {
        if (state != GameState.PLAYING) {
            return publishResult(TurnResult.refused("This level is over. Restart it or start the next one."));
        }
        TurnResult result;
        try {
            result = action.perform(this);
        } catch (InvalidMoveException e) {
            result = TurnResult.refused(e.getMessage());
        }
        if (!result.isAccepted()) {
            return publishResult(result);
        }
        turn++;
        StringBuilder text = new StringBuilder(result.getMessage());
        checkWinOrLoss();
        if (state == GameState.PLAYING) {
            floodSystem.advanceTurn(map);
            text.append(' ').append(floodSystem.getLastReport());
            checkWinOrLoss();
        }
        if (state != GameState.PLAYING) {
            text.append(' ').append(endMessage);
        }
        return publishResult(TurnResult.accepted(text.toString().trim()));
    }

    /** Win: enough residents are rescued. Loss: the Danger Meter is full, or the turns ran out. */
    public void checkWinOrLoss() {
        if (state != GameState.PLAYING) {
            return;
        }
        if (map.countRescued() >= getRescueTarget()) {
            state = GameState.WON;
            int bonus = UNUSED_TOOL_BONUS * inventory.getTotalQuantity();
            scoreManager.addPoints(bonus, true);
            endMessage = "LEVEL COMPLETE! " + map.countRescued() + " residents rescued. Bonus for unused tools: +" + bonus + ".";
        } else if (floodSystem.isCritical()) {
            state = GameState.LOST;
            endMessage = "LEVEL FAILED. The Danger Meter reached " + floodSystem.getMaxDanger() + ".";
        } else if (turn >= getTurnLimit()) {
            state = GameState.LOST;
            endMessage = "LEVEL FAILED. You ran out of turns with " + map.countRescued() + " of "
                    + getRescueTarget() + " residents rescued.";
        }
    }

    // ---- helpers used by the Action classes (package private, so views cannot call them) ----

    Rescuer rescuerAt(int index) throws InvalidMoveException {
        List<Rescuer> rescuers = map.getRescuers();
        if (index < 0 || index >= rescuers.size()) {
            throw new InvalidMoveException("There is no rescuer number " + (index + 1) + ".");
        }
        return rescuers.get(index);
    }

    /** After a rescuer moves or uses a tool: pick up a waiting resident and drop off at the safe zone. */
    String resolveArrival(Rescuer rescuer) {
        StringBuilder text = new StringBuilder();
        Resident waiting = rescuer.getPosition().getResident();
        Resident picked = rescuer.tryPickUp();
        if (picked != null) {
            text.append(picked.getDisplayName()).append(" joins ").append(rescuer.getName()).append(". ");
        } else if (waiting != null && !waiting.isOnRoof() && !waiting.isRescued() && !waiting.isEscorted()) {
            text.append(rescuer.getNoRoomMessage(waiting)).append(' ');
        }
        for (Resident saved : rescuer.dropOffAtSafeZone()) {
            int points = saved.getRescuePoints() * level.getNumber();
            scoreManager.addPoints(points);
            text.append(saved.getDisplayName()).append(" is safe! +").append(points).append(" points. ");
        }
        return text.toString().trim();
    }

    /** Gives objective points if the obstacle was solved by this action. */
    boolean awardObjective(Obstacle obstacle, boolean wasResolved) {
        if (obstacle != null && !wasResolved && obstacle.isResolved()) {
            scoreManager.addPoints(OBJECTIVE_POINTS);
            return true;
        }
        return false;
    }

    // ---- read access for views ----

    public RescueEquipment findEquipment(String name) {
        for (RescueEquipment tool : equipmentList) {
            if (tool.getName().equalsIgnoreCase(name)) {
                return tool;
            }
        }
        return null;
    }

    public List<RescueEquipment> getEquipmentList() {
        return Collections.unmodifiableList(equipmentList);
    }

    public Level getLevel() {
        return level;
    }

    public GridMap getMap() {
        return map;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public FloodSystem getFloodSystem() {
        return floodSystem;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public GameState getState() {
        return state;
    }

    public boolean isOver() {
        return state != GameState.PLAYING;
    }

    public int getTurn() {
        return turn;
    }

    public int getTurnsLeft() {
        return Math.max(0, getTurnLimit() - turn);
    }

    /** The active win goal: the normal target, or every resident in Full Rescue mode. */
    public int getRescueTarget() {
        return fullRescue ? map.getResidents().size() : level.getRescueTarget();
    }

    /** Turn budget for the active mode. */
    public int getTurnLimit() {
        return level.getTurnLimit(fullRescue);
    }

    public boolean isFullRescueMode() {
        return fullRescue;
    }

    public String getMessage() {
        return message;
    }

    public String getEndMessage() {
        return endMessage;
    }

    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    public void removeListener(GameListener listener) {
        listeners.remove(listener);
    }

    private TurnResult publishResult(TurnResult result) {
        publish(result.getMessage());
        return result;
    }

    private void publish(String newMessage) {
        message = newMessage;
        for (GameListener listener : new ArrayList<>(listeners)) {
            listener.onGameChanged(this, newMessage);
        }
    }
}
