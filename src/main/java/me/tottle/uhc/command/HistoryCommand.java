package me.tottle.uhc.command;

import me.tottle.uhc.UHCPlugin;
import me.tottle.uhc.listener.HistoryListener;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HistoryCommand implements CommandExecutor {

    private final UHCPlugin plugin;

    public HistoryCommand(UHCPlugin plugin) {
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
            sender.sendMessage(
                    "Only players can use this command."
            );
            return true;
        }

        HistoryListener historyListener =
                new HistoryListener(plugin);

        historyListener.openHistory(player, 0);

        return true;
    }
}