package model;

/** Deep, fast water. Only a rescuer who has a rescue boat can cross it. */
public class DeepWater extends Obstacle {
    private final int depth;

    public DeepWater(int depth) {
        super("Deep water");
        this.depth = depth;
    }

    public int getDepth() {
        return depth;
    }

    @Override
    public boolean canPass(Rescuer rescuer) {
        return rescuer.isOnBoat();
    }

    @Override
    public String getHint() {
        return "The water is " + depth + " m deep. Only a rescue boat can cross it.";
    }
}
