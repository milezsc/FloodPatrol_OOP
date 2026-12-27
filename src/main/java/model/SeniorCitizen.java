package model;

/** A senior citizen. Walks slowly and needs support, so takes two spaces. Worth the most points. */
public class SeniorCitizen extends Resident {
    private static final int ESCORT_SPACE = 2;
    private static final int RESCUE_POINTS = 200;

    public SeniorCitizen(String name, boolean onRoof) {
        super(name, onRoof);
    }

    @Override
    public String getTypeName() {
        return "Senior citizen";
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
        return "I cannot walk fast. Please help me!";
    }
}
