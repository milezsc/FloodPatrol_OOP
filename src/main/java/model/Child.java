package model;

/** A child. Small and scared. Needs one space, and is worth extra points. */
public class Child extends Resident {
    private static final int ESCORT_SPACE = 1;
    private static final int RESCUE_POINTS = 150;

    public Child(String name, boolean onRoof) {
        super(name, onRoof);
    }

    @Override
    public String getTypeName() {
        return "Child";
    }

    @Override
    public int getEscortSpace() {
        return ESCORT_SPACE;
    }

    @Override
    public int getRescuePoints() {
        return RESCUE_POINTS;
    }

    @Override
    public String getCallForHelp() {
        return "I am scared! Please help me!";
    }
}
