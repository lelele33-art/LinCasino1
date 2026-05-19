package lincasino.table;

import org.bukkit.Location;

public class CasinoTable {

    private final String id;
    private final Location location;
    private boolean occupied;

    public CasinoTable(String id, Location location) {
        this.id = id;
        this.location = location;
        this.occupied = false;
    }

    public String getId() {
        return id;
    }

    public Location getLocation() {
        return location;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }
}