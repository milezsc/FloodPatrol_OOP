package com.floodpatrol.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Inventory {
    private final Map<String, RescueEquipment> equipmentCatalog;
    private final Map<String, Integer> currentQuantities;
    private final Map<String, Integer> initialQuantities;

    public Inventory() {
        this.equipmentCatalog = new LinkedHashMap<>();
        this.currentQuantities = new LinkedHashMap<>();
        this.initialQuantities = new LinkedHashMap<>();
    }

    public void registerPermanentEquipment(RescueEquipment equipment) {
        String id = equipment.getId();
        equipmentCatalog.put(id, equipment);
        currentQuantities.put(id, 1);
        initialQuantities.put(id, 1);
    }

    public void registerEquipment(RescueEquipment equipment, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Equipment quantity cannot be negative.");
        }
        String id = equipment.getId();
        equipmentCatalog.put(id, equipment);
        currentQuantities.put(id, quantity);
        initialQuantities.put(id, quantity);
    }

    public RescueEquipment getEquipment(String id) {
        return equipmentCatalog.get(id);
    }

    public Map<String, RescueEquipment> getAllEquipment() {
        return Collections.unmodifiableMap(equipmentCatalog);
    }

    public boolean isPermanent(String id) {
        RescueEquipment eq = equipmentCatalog.get(id);
        return eq != null && eq.isPermanent();
    }

    public int getQuantity(String id) {
        return currentQuantities.getOrDefault(id, 0);
    }

    public boolean hasAvailable(String id) {
        return isPermanent(id) || getQuantity(id) > 0;
    }

    public boolean consume(String id) {
        if (isPermanent(id)) {
            return true;
        }
        int current = getQuantity(id);
        if (current <= 0) {
            return false;
        }
        currentQuantities.put(id, current - 1);
        return true;
    }

    public int getTotalRemainingUnits() {
        int total = 0;
        for (String id : equipmentCatalog.keySet()) {
            if (!isPermanent(id)) {
                total += currentQuantities.getOrDefault(id, 0);
            }
        }
        return total;
    }

    public int getTotalUsedUnits() {
        int used = 0;
        for (String id : equipmentCatalog.keySet()) {
            if (!isPermanent(id)) {
                used += initialQuantities.getOrDefault(id, 0) - currentQuantities.getOrDefault(id, 0);
            }
        }
        return used;
    }
}
