package model;

/** Fallen debris on a road. It needs one clearing tool hit for each point of size. */
public class Debris extends Obstacle {
    private int hitsLeft;

    public Debris(int size) {
        super("Debris");
        this.hitsLeft = Math.max(1, size);
    }

    public int getHitsLeft() {
        return hitsLeft;
    }

    @Override
    public boolean canPass(Rescuer rescuer) {
        return isResolved();
    }

    @Override
    public boolean clear() {
        if (isResolved()) {
            return false;
        }
        hitsLeft--;
        if (hitsLeft == 0) {
            setResolved(true);
        }
        return true;
    }

    @Override
    public String getHint() {
        return "Debris blocks the road. Use clearing tools (" + hitsLeft + " more needed).";
    }
}
