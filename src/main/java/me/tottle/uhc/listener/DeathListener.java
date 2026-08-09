package me.tottle.uhc.listener;

import me.tottle.uhc.UHCPlugin;
import me.tottle.uhc.model.DeadPlayer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.event.player.PlayerRespawnEvent;
import java.util.Random;


import java.time.LocalDateTime;
import java.util.UUID;

public class DeathListener implements Listener {

    private final UHCPlugin plugin;
    private final NamespacedKey deadPlayerKey;

    public DeathListener(UHCPlugin plugin) {
        this.plugin = plugin;
        this.deadPlayerKey = new NamespacedKey(plugin, "dead_player_uuid");
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {

        Player player = event.getEntity();

        // Register the player as dead
        DeadPlayer deadPlayer = new DeadPlayer(
                player.getUniqueId(),
                player.getName(),
                LocalDateTime.now(),
                player.getLocation().clone()
        );

        plugin.getDeadPlayerManager().addDeadPlayer(deadPlayer);

        plugin.getPlayerHistoryManager().setDeathDate(
                player.getUniqueId(),
                LocalDateTime.now()
        );

        // Get death cause
        String cause = getDeathCause(player);

        // Get coordinates
        Location location = player.getLocation();

        String coordinates = String.format(
                "%d, %d, %d",
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ()
        );

        // Get messages from config
        String title = plugin.getConfig().getString(
                "death.title",
                "&c%player% Died"
        );

        String subtitle = plugin.getConfig().getString(
                "death.subtitle",
                "&7%cause% &8| &f%coordinates%"
        );

        String chat = plugin.getConfig().getString(
                "death.chat",
                "&c%player% &7died from &f%cause% &7at &f%coordinates%"
        );

        // Replace placeholders
        title = replacePlaceholders(
                title,
                player,
                cause,
                coordinates
        );

        subtitle = replacePlaceholders(
                subtitle,
                player,
                cause,
                coordinates
        );

        chat = replacePlaceholders(
                chat,
                player,
                cause,
                coordinates
        );

        // Create title components
        var titleComponent =
                LegacyComponentSerializer.legacyAmpersand()
                        .deserialize(title);

        var subtitleComponent =
                LegacyComponentSerializer.legacyAmpersand()
                        .deserialize(subtitle);

        // Send title to everyone online
        for (Player onlinePlayer :
                plugin.getServer().getOnlinePlayers()) {

            onlinePlayer.showTitle(
                    net.kyori.adventure.title.Title.title(
                            titleComponent,
                            subtitleComponent
                    )
            );
        }

        // Send death message to chat
        plugin.getServer().broadcast(
                LegacyComponentSerializer.legacyAmpersand()
                        .deserialize(chat)
        );

        // Create the player's head
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);

        SkullMeta meta = (SkullMeta) head.getItemMeta();

        if (meta == null) {
            return;
        }

        meta.setOwningPlayer(player);

        // Store dead player's UUID inside the head
        meta.getPersistentDataContainer().set(
                deadPlayerKey,
                PersistentDataType.STRING,
                player.getUniqueId().toString()
        );

        head.setItemMeta(meta);

        // Drop the head at death location
        Item droppedHead = player.getWorld().dropItemNaturally(
                player.getLocation(),
                head
        );

        // Prevent the head from despawning
        droppedHead.setUnlimitedLifetime(true);
        deadPlayer.setHeadLocation(droppedHead.getLocation().clone());
    }
    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {

        Player player = event.getPlayer();

        DeadPlayer deadPlayer =
                plugin.getDeadPlayerManager()
                        .getDeadPlayer(player.getUniqueId());

        if (deadPlayer == null) {
            return;
        }

        Location headLocation = deadPlayer.getHeadLocation();

        if (headLocation == null) {
            return;
        }

        // 3 chunks = 48 blocks
        int radius = 48;

        Random random = new Random();

        double angle = random.nextDouble() * Math.PI * 2;
        double distance = Math.sqrt(random.nextDouble()) * radius;

        double x = headLocation.getX()
                + Math.cos(angle) * distance;

        double z = headLocation.getZ()
                + Math.sin(angle) * distance;

        Location spawnLocation =
                new Location(
                        headLocation.getWorld(),
                        x,
                        headLocation.getY(),
                        z
                );

        // Find the highest safe block
        int highestY =
                headLocation.getWorld()
                        .getHighestBlockYAt(
                                spawnLocation.getBlockX(),
                                spawnLocation.getBlockZ()
                        );

        spawnLocation.setY(highestY + 1);

        spawnLocation.setYaw(player.getLocation().getYaw());
        spawnLocation.setPitch(player.getLocation().getPitch());

        event.setRespawnLocation(spawnLocation);
    }

    private String getDeathCause(Player player) {

        EntityDamageEvent damageEvent =
                player.getLastDamageCause();

        if (damageEvent == null) {
            return "Unknown";
        }

        String cause = damageEvent.getCause().name()
                .toLowerCase()
                .replace("_", " ");

        return capitalizeWords(cause);
    }

    private String capitalizeWords(String text) {

        String[] words = text.split(" ");
        StringBuilder result = new StringBuilder();

        for (String word : words) {

            if (word.isEmpty()) {
                continue;
            }

            result.append(
                    Character.toUpperCase(word.charAt(0))
            );

            if (word.length() > 1) {
                result.append(word.substring(1));
            }

            result.append(" ");
        }

        return result.toString().trim();
    }

    private String replacePlaceholders(
            String text,
            Player player,
            String cause,
            String coordinates
    ) {

        return text
                .replace("%player%", player.getName())
                .replace("%cause%", cause)
                .replace("%coordinates%", coordinates);
    }
}