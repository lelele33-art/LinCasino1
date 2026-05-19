package lincasino.game.slots;

import org.bukkit.Location;
import org.bukkit.entity.ItemFrame;

import java.util.HashMap;
import java.util.Map;

public class WorldSlotsManager {

    private final Map<Location, SlotsMachine> machines = new HashMap<>();

    public void registerMachine(ItemFrame frame1,
                                ItemFrame frame2,
                                ItemFrame frame3,
                                Location buttonLocation) {

        SlotsMachine machine = new SlotsMachine(
                frame1,
                frame2,
                frame3
        );

        machines.put(buttonLocation, machine);
    }

    public SlotsMachine getMachine(Location location) {
        return machines.get(location);
    }

    public boolean hasMachine(Location location) {
        return machines.containsKey(location);
    }
}