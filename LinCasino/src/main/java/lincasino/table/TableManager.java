package lincasino.table;

import org.bukkit.Location;

import java.util.HashMap;
import java.util.Map;

public class TableManager {

    private final Map<String, CasinoTable> tables = new HashMap<>();

    public void registerTable(String id, Location location) {
        tables.put(id, new CasinoTable(id, location));
    }

    public CasinoTable getTable(String id) {
        return tables.get(id);
    }

    public CasinoTable getNearestTable(Location location) {

        CasinoTable nearest = null;
        double nearestDistance = 5;

        for (CasinoTable table : tables.values()) {

            double distance = table.getLocation().distance(location);

            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = table;
            }
        }

        return nearest;
    }
}