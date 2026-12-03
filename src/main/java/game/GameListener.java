package game;

/** A view (console or JavaFX) registers as a listener and redraws itself when the game changes. */
public interface GameListener {
    void onGameChanged(GameController controller, String message);
}
