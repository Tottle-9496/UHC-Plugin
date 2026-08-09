package me.tottle.uhc.listener;

import me.tottle.uhc.UHCPlugin;
import me.tottle.uhc.model.DeadPlayer;
import org.bukkit.Location;
import org.bukkit.block.Chest;
import org.bukkit.block.DoubleChest;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.Material;

import java.util.UUID;

public class HeadStorageListener implements Listener {

    private final UHCPlugin plugin;

    public HeadStorageListener(UHCPlugin plugin) {
        this.plugin = plugin;
    }
    private boolean isBundle(ItemStack item) {
        return item != null
                && item.getType() == Material.BUNDLE;
    }

    private boolean isDeadPlayerHead(ItemStack item) {
        return item != null
                && plugin.getHeadTracker().getDeadPlayerUUID(item) != null;
    }

    private boolean isForbiddenInventory(InventoryType type) {
        return type == InventoryType.ENDER_CHEST
                || type == InventoryType.SHULKER_BOX;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {

        Inventory topInventory = event.getView().getTopInventory();

        // Block death heads from entering forbidden containers.
        if (isForbiddenInventory(topInventory.getType())) {

            if (isDeadPlayerHead(event.getCursor())
                    || isDeadPlayerHead(event.getCurrentItem())) {

                event.setCancelled(true);
                return;
            }
        }

        // After the click happens, check whether a death head
        // is now inside a normal chest.
        if (topInventory.getType() == InventoryType.CHEST) {

            plugin.getServer().getScheduler().runTask(
                    plugin,
                    () -> updateChestHeads(topInventory)
            );
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {

        Inventory topInventory = event.getView().getTopInventory();

        if (isForbiddenInventory(topInventory.getType())) {

            if (isDeadPlayerHead(event.getOldCursor())) {
                event.setCancelled(true);
                return;
            }
        }

        if (topInventory.getType() == InventoryType.CHEST) {

            plugin.getServer().getScheduler().runTask(
                    plugin,
                    () -> updateChestHeads(topInventory)
            );
        }
    }
    @EventHandler
    public void onBundleInteraction(InventoryClickEvent event) {

        ItemStack cursor = event.getCursor();
        ItemStack clicked = event.getCurrentItem();

        // Death head cannot be placed into a Bundle.
        if (isDeadPlayerHead(cursor) && isBundle(clicked)) {
            event.setCancelled(true);
            return;
        }

        // Also block attempts involving a Bundle while holding
        // the death head.
        if (isBundle(cursor) && isDeadPlayerHead(clicked)) {
            event.setCancelled(true);
        }
    }
    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {

        ItemStack item = event.getItemInHand();

        if (!isDeadPlayerHead(item)) {
            return;
        }

        event.setCancelled(true);
    }

    private void updateChestHeads(Inventory inventory) {

        Location chestLocation = getChestLocation(inventory);

        if (chestLocation == null) {
            return;
        }

        for (ItemStack item : inventory.getContents()) {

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
                    chestLocation.clone()
            );
        }
    }

    private Location getChestLocation(Inventory inventory) {

        Object holder = inventory.getHolder();

        if (holder instanceof Chest chest) {
            return chest.getLocation();
        }

        if (holder instanceof DoubleChest doubleChest) {
            return doubleChest.getLocation();
        }

        return null;
    }
}