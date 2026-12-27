package model;

/**
 * Something that blocks a route. Subclasses decide when a rescuer may pass.
 * The two abstract methods are the contract. clear() and secure() are optional hooks:
 * by default an obstacle cannot be handled that way.
 */
public abstract class Obstacle {
    private final String name;
    private boolean resolved;

    protected Obstacle(String name) {
        this.name = name;
    }

    /** True if this rescuer may walk through the obstacle right now. */
    public abstract boolean canPass(Rescuer rescuer);

    /** A short tip that tells the player how to get past. */
    public abstract String getHint();

    /** Hook for clearing tools. Returns true if one hit was applied. */
    public boolean clear() {
        return false;
    }

    /** Hook for a rope or ladder. Returns true if the obstacle is now secured. */
    public boolean secure() {
        return false;
    }

    public String getName() {
        return name;
    }

    public boolean isResolved() {
        return resolved;
    }

    protected void setResolved(boolean resolved) {
        this.resolved = resolved;
    }

    @Override
    public String toString() {
        return name;
    }
}
