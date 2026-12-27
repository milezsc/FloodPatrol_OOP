package model;

/**
 * The condition of one map tile.
 * Each constant decides for itself if a rescuer may walk into it, so no if/else chain is needed.
 */
public enum TileState {
    SAFE("Safe ground") {
        @Override
        public boolean allowsEntry(boolean hasBoat) {
            return true;
        }
    },
    FLOODED("Floodwater") {
        @Override
        public boolean allowsEntry(boolean hasBoat) {
            return hasBoat;
        }
    },
    BLOCKED("Blocked") {
        @Override
        public boolean allowsEntry(boolean hasBoat) {
            return false;
        }
    },
    OCCUPIED("Occupied") {
        @Override
        public boolean allowsEntry(boolean hasBoat) {
            return false;
        }
    };

    private final String label;

    TileState(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** True if a rescuer may enter a tile in this state. */
    public abstract boolean allowsEntry(boolean hasBoat);
}
