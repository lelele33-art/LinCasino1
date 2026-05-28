package lincasino.listener;

import lincasino.LinCasino;
import lincasino.game.slots.WorldSlots;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import lincasino.game.slots.SlotsMachine;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class WorldSlotsListener implements Listener {

    private final LinCasino plugin;
    private final WorldSlots worldSlots;

    public WorldSlotsListener(LinCasino plugin) {
        this.plugin = plugin;
        this.worldSlots = new WorldSlots(
                plugin,
                plugin.getBetManager()
        );
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {

        Player player = event.getPlayer();

        if (event.getClickedBlock() == null) {
            return;
        }

        Block block = event.getClickedBlock();

        if (block.getType() != Material.STONE_BUTTON) {
            return;
        }

        if (!isInCasinoArea(block.getLocation())) {

            player.sendMessage("§cКазино-автоматы работают только в здании казино.");

            return;
        }

        List<ItemFrame> frames = new ArrayList<>();

        for (Entity entity : block.getWorld().getNearbyEntities(
                block.getLocation(),
                4,
                4,
                4
        )) {

            if (entity instanceof ItemFrame) {
                frames.add((ItemFrame) entity);
            }
        }

        if (frames.size() < 3) {
            player.sendMessage("§cРядом не найдено 3 рамок.");
            return;
        }

        // Сортируем рамки слева направо
        frames.sort(Comparator.comparingDouble(frame ->
                frame.getLocation().getX()));

        ItemFrame frame1 = frames.get(0);
        ItemFrame frame2 = frames.get(1);
        ItemFrame frame3 = frames.get(2);

        Location buttonLocation = block.getLocation();

        if (!plugin.getWorldSlotsManager().hasMachine(buttonLocation)) {

            plugin.getWorldSlotsManager().registerMachine(
                    frame1,
                    frame2,
                    frame3,
                    buttonLocation
            );
        }

        SlotsMachine machine =
                plugin.getWorldSlotsManager().getMachine(buttonLocation);

        if (machine.isSpinning()) {
            player.sendMessage("§cЭтот автомат уже занят.");
            return;
        }

        if (plugin.getBetManager().isPlayerBusy(player)) {

            player.sendMessage("§cТы уже участвуешь в другой игре.");

            return;
        }

        plugin.getBetManager().requestBet(player, "slots", bet -> {
            player.sendMessage("§aСтавка принята: §e" + String.format("%.2f", bet) + "$");
            worldSlots.startSpin(player, machine, bet);
        });
    }
    private boolean isInCasinoArea(Location location) {
        String worldName = plugin.getConfig().getString("casino-area.world", "world");

        if (!location.getWorld().getName().equals(worldName)) {
            return false;
        }

        double x = plugin.getConfig().getDouble("casino-area.center.x");
        double y = plugin.getConfig().getDouble("casino-area.center.y");
        double z = plugin.getConfig().getDouble("casino-area.center.z");
        double radius = plugin.getConfig().getDouble("casino-area.radius", 50);

        Location center = new Location(location.getWorld(), x, y, z);

        return center.distance(location) <= radius;
    }
}