package model;

/** An adult. Needs one space and is worth the base points. */
public class Adult extends Resident {
    private static final int ESCORT_SPACE = 1;
    private static final int RESCUE_POINTS = 100;

    public Adult(String name, boolean onRoof) {
        super(name, onRoof);
    }

    @Override
    public String getTypeName() {
        return "Adult";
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
        return "Please help us!";
    }
}
