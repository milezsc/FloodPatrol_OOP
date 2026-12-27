package model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tracks equipment quantities and the materials the team has spent.
 * The quantities are private and change only through addEquipment() and useEquipment(),
 * so a count can never drop below zero.
 */
public class Inventory {
    private static final String CLEARING_TOOLS = "Clearing Tools";

    private final Map<String, Integer> quantities = new LinkedHashMap<>();
    private int materialsSpent;

    public Inventory() {
    }

    public Inventory(Map<String, Integer> startingItems) {
        for (Map.Entry<String, Integer> item : startingItems.entrySet()) {
            addEquipment(item.getKey(), item.getValue());
        }
    }

    /** The inventory name of the clearing tools, which are not a RescueEquipment class. */
    public static String clearingToolsName() {
        return CLEARING_TOOLS;
    }

    public final void addEquipment(String name, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Cannot add a negative amount of " + name);
        }
        quantities.merge(name, amount, Integer::sum);
    }

    /** Uses one item. Returns false (and changes nothing) if none are left. */
    public boolean useEquipment(String name) {
        int current = getQuantity(name);
        if (current <= 0) {
            return false;
        }
        quantities.put(name, current - 1);
        return true;
    }

    public boolean hasEquipment(String name) {
        return getQuantity(name) > 0;
    }

    public int getQuantity(String name) {
        return quantities.getOrDefault(name, 0);
    }

    public int getTotalQuantity() {
        int total = 0;
        for (int amount : quantities.values()) {
            total += amount;
        }
        return total;
    }

    /** A read only copy of all quantities, in a fixed order. */
    public Map<String, Integer> getAll() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(quantities));
    }

    public void spendMaterials(int amount) {
        if (amount > 0) {
            materialsSpent += amount;
        }
    }

    public int getMaterialsSpent() {
        return materialsSpent;
    }
}
