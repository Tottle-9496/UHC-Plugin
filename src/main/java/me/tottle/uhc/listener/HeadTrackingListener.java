package me.tottle.uhc.listener;

import me.tottle.uhc.UHCPlugin;
import me.tottle.uhc.model.DeadPlayer;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class HeadTrackingListener implements Listener {

    private final UHCPlugin plugin;

    public HeadTrackingListener(UHCPlugin plugin) {
        this.plugin = plugin;

        // Update carried heads every tick.
        plugin.getServer().getScheduler().runTaskTimer(
                plugin,
                this::updateCarriedHeads,
                1L,
                1L
        );
    }

    @EventHandler
    public void onItemPickup(EntityPickupItemEvent event) {

        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        Item item = event.getItem();

        UUID uuid = plugin.getHeadTracker()
                .getDeadPlayerUUID(item.getItemStack());

        if (uuid == null) {
            return;
        }

        DeadPlayer deadPlayer =
                plugin.getDeadPlayerManager().getDeadPlayer(uuid);

        if (deadPlayer == null) {
            return;
        }

        // The pickup happens after this event,
        // so wait one tick before checking the player's inventory.
        plugin.getServer().getScheduler().runTask(
                plugin,
                () -> deadPlayer.setHeadLocation(
                        player.getLocation().clone()
                )
        );
    }

    private void updateCarriedHeads() {

        for (Player player : plugin.getServer().getOnlinePlayers()) {

            for (ItemStack item : player.getInventory().getContents()) {

                UUID uuid = plugin.getHeadTracker()
                        .getDeadPlayerUUID(item);

                if (uuid == null) {
                    continue;
                }

                DeadPlayer deadPlayer =
                        plugin.getDeadPlayerManager()
                                .getDeadPlayer(uuid);

                if (deadPlayer == null) {
                    continue;
                }

                deadPlayer.setHeadLocation(
                        player.getLocation().clone()
                );
            }
        }
    }
}