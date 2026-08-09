package me.tottle.uhc.listener;

import me.tottle.uhc.UHCPlugin;
import me.tottle.uhc.model.DeadPlayer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.UUID;

public class DeadMovementListener implements Listener {

    private final UHCPlugin plugin;

    public DeadMovementListener(UHCPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {

        Player player = event.getPlayer();

        UUID uuid = player.getUniqueId();

        // Only restrict dead players
        if (!plugin.getDeadPlayerManager().isDead(uuid)) {
            return;
        }

        DeadPlayer deadPlayer =
                plugin.getDeadPlayerManager().getDeadPlayer(uuid);

        if (deadPlayer == null) {
            return;
        }

        Location center = deadPlayer.getHeadLocation();

        if (center == null) {
            player.sendActionBar("§cHead location is NULL");
            return;
        }

        // DEBUG: show the chunk containing the head
        player.sendActionBar(
                "§eHead: §f"
                        + center.getBlockX()
                        + ", "
                        + center.getBlockY()
                        + ", "
                        + center.getBlockZ()
        );

        int radius = plugin.getConfig().getInt(
                "dead-player.chunk-radius",
                3
        );

        Location to = event.getTo();

        if (to == null) {
            return;
        }

        int playerChunkX = to.getChunk().getX();
        int playerChunkZ = to.getChunk().getZ();

        int centerChunkX = center.getChunk().getX();
        int centerChunkZ = center.getChunk().getZ();

        int distanceX = Math.abs(playerChunkX - centerChunkX);
        int distanceZ = Math.abs(playerChunkZ - centerChunkZ);

        if (distanceX > radius || distanceZ > radius) {
            event.setTo(event.getFrom());
        }
    }
}