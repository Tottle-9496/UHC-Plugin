package me.tottle.uhc.manager;

import me.tottle.uhc.UHCPlugin;
import me.tottle.uhc.model.DeadPlayer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;

import java.util.UUID;

public class HeadTracker {

    private final UHCPlugin plugin;
    private final NamespacedKey deadPlayerKey;

    public HeadTracker(UHCPlugin plugin) {
        this.plugin = plugin;
        this.deadPlayerKey = new NamespacedKey(plugin, "dead_player_uuid");
    }

    public UUID getDeadPlayerUUID(ItemStack item) {

        if (item == null || !item.hasItemMeta()) {
            return null;
        }

        ItemMeta meta = item.getItemMeta();

        String uuidString = meta.getPersistentDataContainer().get(
                deadPlayerKey,
                PersistentDataType.STRING
        );

        if (uuidString == null) {
            return null;
        }

        try {
            return UUID.fromString(uuidString);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public void updateGroundHeadLocation(Item item) {

        UUID uuid = getDeadPlayerUUID(item.getItemStack());

        if (uuid == null) {
            return;
        }

        DeadPlayer deadPlayer =
                plugin.getDeadPlayerManager().getDeadPlayer(uuid);

        if (deadPlayer == null) {
            return;
        }

        deadPlayer.setHeadLocation(
                item.getLocation().clone()
        );
    }

    public Location getHeadLocation(UUID uuid) {

        DeadPlayer deadPlayer =
                plugin.getDeadPlayerManager().getDeadPlayer(uuid);

        if (deadPlayer == null) {
            return null;
        }

        return deadPlayer.getHeadLocation();
    }
}