package model;

/** Thrown when a rescuer tries to make a move that the rules do not allow. */
public class InvalidMoveException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidMoveException(String message) {
        super(message);
    }
}
