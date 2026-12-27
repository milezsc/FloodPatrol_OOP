package com.floodpatrol.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Rescuer {
    private final String id;
    private final String name;
    private Position position;
    private boolean inBoat;
    private final List<Resident> escortedResidents;

    public Rescuer(String id, String name, Position startingPosition) {
        this.id = id;
        this.name = name;
        this.position = startingPosition;
        this.inBoat = false;
        this.escortedResidents = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
        for (Resident resident : escortedResidents) {
            resident.setPosition(position);
        }
    }

    public boolean isInBoat() {
        return inBoat;
    }

    public void setInBoat(boolean inBoat) {
        this.inBoat = inBoat;
    }

    public int getMaxCapacity() {
        return inBoat ? 2 : 1;
    }

    public boolean canEscortMore() {
        return escortedResidents.size() < getMaxCapacity();
    }

    public List<Resident> getEscortedResidents() {
        return Collections.unmodifiableList(escortedResidents);
    }

    public int getEscortedCount() {
        return escortedResidents.size();
    }

    public boolean addEscortedResident(Resident resident) {
        if (!canEscortMore() || escortedResidents.contains(resident)) {
            return false;
        }
        resident.setRescued(true);
        resident.setPosition(this.position);
        escortedResidents.add(resident);
        return true;
    }

    public Resident releaseLastEscortedResident() {
        if (escortedResidents.isEmpty()) {
            return null;
        }
        Resident released = escortedResidents.remove(escortedResidents.size() - 1);
        released.setRescued(false);
        released.setPosition(this.position);
        return released;
    }

    public List<Resident> evacuateAll() {
        List<Resident> evacuatedNow = new ArrayList<>(escortedResidents);
        for (Resident resident : evacuatedNow) {
            resident.markEvacuated();
        }
        escortedResidents.clear();
        return evacuatedNow;
    }
}
