package game;

/** The answer to one action. A refused action does not use up a turn. */
public final class TurnResult {
    private final boolean accepted;
    private final String message;

    private TurnResult(boolean accepted, String message) {
        this.accepted = accepted;
        this.message = message;
    }

    public static TurnResult accepted(String message) {
        return new TurnResult(true, message);
    }

    public static TurnResult refused(String message) {
        return new TurnResult(false, message);
    }

    public boolean isAccepted() {
        return accepted;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return (accepted ? "OK: " : "Refused: ") + message;
    }
}
