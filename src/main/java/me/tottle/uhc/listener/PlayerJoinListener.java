package me.tottle.uhc.listener;

import me.tottle.uhc.UHCPlugin;
import me.tottle.uhc.data.PlayerData;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final UHCPlugin plugin;

    public PlayerJoinListener(UHCPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {

        Player player = event.getPlayer();

        PlayerData existingPlayer =
                plugin.getPlayerHistoryManager()
                        .getPlayer(player.getUniqueId());

        // Returning player
        if (existingPlayer != null) {
            return;
        }

        // First time joining
        PlayerData playerData =
                plugin.getPlayerHistoryManager()
                        .registerPlayer(
                                player.getUniqueId(),
                                player.getName()
                        );

        String title = ChatColor.translateAlternateColorCodes(
                '&',
                plugin.getConfig().getString(
                        "welcome.title",
                        "&6Welcome!"
                )
        );

        String subtitle = ChatColor.translateAlternateColorCodes(
                '&',
                plugin.getConfig().getString(
                        "welcome.subtitle",
                        "&7Good luck surviving."
                )
        );

        player.sendTitle(
                title,
                subtitle,
                10,
                70,
                20
        );

        plugin.getLogger().info(
                player.getName()
                        + " joined for the first time (#"
                        + playerData.getJoinNumber()
                        + ")"
        );
    }
}