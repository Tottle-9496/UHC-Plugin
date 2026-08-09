package me.tottle.uhc.command;

import me.tottle.uhc.UHCPlugin;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ReviveCommand implements CommandExecutor {

    private final UHCPlugin plugin;

    public ReviveCommand(UHCPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {

        if (!(sender instanceof Player player)) {
            return true;
        }

        plugin.getDeadPlayerManager()
                .revivePlayer(player.getUniqueId());

        player.setGameMode(GameMode.SURVIVAL);
        player.sendMessage("§aYou have been revived!");

        return true;
    }
}