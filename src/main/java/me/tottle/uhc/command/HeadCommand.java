package me.tottle.uhc.command;

import me.tottle.uhc.UHCPlugin;
import me.tottle.uhc.model.DeadPlayer;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;

import java.util.UUID;

public class HeadCommand implements CommandExecutor {

    private final UHCPlugin plugin;
    private final NamespacedKey deadPlayerKey;

    public HeadCommand(UHCPlugin plugin) {
        this.plugin = plugin;
        this.deadPlayerKey =
                new NamespacedKey(plugin, "dead_player_uuid");
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage(
                    "Only players can use this command."
            );
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(
                    "Usage: /head <player>"
            );
            return true;
        }

        Player target = plugin.getServer()
                .getPlayerExact(args[0]);

        UUID uuid;

        if (target != null) {
            uuid = target.getUniqueId();
        } else {
            player.sendMessage(
                    "That player must be online."
            );
            return true;
        }

        DeadPlayer deadPlayer =
                plugin.getDeadPlayerManager()
                        .getDeadPlayer(uuid);

        if (deadPlayer == null) {
            player.sendMessage(
                    "That player is not dead."
            );
            return true;
        }

        ItemStack head =
                new ItemStack(Material.PLAYER_HEAD);

        SkullMeta meta =
                (SkullMeta) head.getItemMeta();

        if (meta == null) {
            return true;
        }

        OfflinePlayer offlinePlayer =
                plugin.getServer()
                        .getOfflinePlayer(uuid);

        meta.setOwningPlayer(offlinePlayer);

        meta.getPersistentDataContainer().set(
                deadPlayerKey,
                PersistentDataType.STRING,
                uuid.toString()
        );

        head.setItemMeta(meta);

        player.getInventory().addItem(head);

        player.sendMessage(
                "You received "
                        + deadPlayer.getName()
                        + "'s head."
        );

        return true;
    }
}