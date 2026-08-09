package me.tottle.uhc.listener;

import me.tottle.uhc.UHCPlugin;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class DeadStateListener implements Listener {

    private final UHCPlugin plugin;

    public DeadStateListener(UHCPlugin plugin) {
        this.plugin = plugin;

        // Continuously clear existing mob targets.
        plugin.getServer().getScheduler().runTaskTimer(
                plugin,
                this::clearDeadPlayerTargets,
                1L,
                10L
        );
    }

    private boolean isDead(Player player) {
        return plugin.getDeadPlayerManager()
                .isDead(player.getUniqueId());
    }

    private void clearDeadPlayerTargets() {

        for (World world : plugin.getServer().getWorlds()) {

            for (LivingEntity entity : world.getLivingEntities()) {

                if (!(entity instanceof Mob mob)) {
                    continue;
                }

                LivingEntity target = mob.getTarget();

                if (target instanceof Player player && isDead(player)) {
                    mob.setTarget(null);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {

        Player player = event.getEntity();

        plugin.getServer().getScheduler().runTask(
                plugin,
                () -> {
                    if (player.isOnline()) {
                        player.setGameMode(GameMode.ADVENTURE);
                    }
                }
        );
    }

    @EventHandler
    public void onEntityTarget(EntityTargetEvent event) {

        if (!(event.getTarget() instanceof Player player)) {
            return;
        }

        if (isDead(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {

        Player player = event.getPlayer();

        if (!isDead(player)) {
            return;
        }

        plugin.getServer().getScheduler().runTask(
                plugin,
                () -> player.setGameMode(GameMode.ADVENTURE)
        );
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {

        Player player = event.getPlayer();

        if (!isDead(player)) {
            return;
        }

        player.setGameMode(GameMode.ADVENTURE);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {

        if (isDead(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {

        if (isDead(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {

        if (!(event.getDamager() instanceof Player player)) {
            return;
        }

        if (isDead(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractEntityEvent event) {

        if (isDead(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {

        if (isDead(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemPickup(EntityPickupItemEvent event) {

        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (isDead(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (isDead(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (isDead(player)) {
            event.setCancelled(true);
        }
    }
}