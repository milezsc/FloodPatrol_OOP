package model;

/** A broken bridge. A rope or a ladder must secure it before anyone can cross. */
public class DamagedBridge extends Obstacle {
    private final int damage;

    public DamagedBridge(int damage) {
        super("Damaged bridge");
        this.damage = damage;
    }

    public int getDamage() {
        return damage;
    }

    @Override
    public boolean canPass(Rescuer rescuer) {
        return isResolved();
    }

    @Override
    public boolean secure() {
        if (isResolved()) {
            return false;
        }
        setResolved(true);
        return true;
    }

    @Override
    public String getHint() {
        return "The bridge is damaged. Secure it with a rope or a ladder first.";
    }
}
