package me.tottle.uhc;

import me.tottle.uhc.listener.DeadStateListener;
import me.tottle.uhc.listener.DeathListener;
import me.tottle.uhc.listener.PlayerJoinListener;
import me.tottle.uhc.manager.DeadPlayerManager;
import me.tottle.uhc.manager.HeadTracker;
import me.tottle.uhc.manager.PlayerHistoryManager;
import org.bukkit.plugin.java.JavaPlugin;
import me.tottle.uhc.listener.HeadTrackingListener;
import me.tottle.uhc.listener.HeadStorageListener;
import me.tottle.uhc.listener.DeadMovementListener;
import me.tottle.uhc.command.ReviveCommand;
import me.tottle.uhc.command.HistoryCommand;
import me.tottle.uhc.listener.HistoryListener;
import me.tottle.uhc.command.HeadCommand;


public final class UHCPlugin extends JavaPlugin {

    private DeadPlayerManager deadPlayerManager;
    private PlayerHistoryManager playerHistoryManager;
    private HeadTracker headTracker;

    @Override
    public void onEnable() {

        saveDefaultConfig();

        deadPlayerManager = new DeadPlayerManager();

        playerHistoryManager = new PlayerHistoryManager(this);
        playerHistoryManager.load();

        headTracker = new HeadTracker(this);

        getServer().getPluginManager().registerEvents(
                new DeathListener(this),
                this
        );

        getServer().getPluginManager().registerEvents(
                new PlayerJoinListener(this),
                this
        );

        getServer().getPluginManager().registerEvents(
                new DeadStateListener(this),
                this
        );

        getServer().getPluginManager().registerEvents(
                new HeadTrackingListener(this),
                this
        );

        getServer().getPluginManager().registerEvents(
                new HeadStorageListener(this),
                this
        );

        getServer().getPluginManager().registerEvents(
                new DeadMovementListener(this),
                this
        );

        getServer().getPluginManager().registerEvents(
                new HistoryListener(this),
                this
        );

        getCommand("revive").setExecutor(
                new ReviveCommand(this)
        );

        getCommand("history").setExecutor(
                new HistoryCommand(this)
        );

        getCommand("head").setExecutor(
                new HeadCommand(this)
        );

        getLogger().info("UHCPlugin has been enabled!");
    }

    @Override
    public void onDisable() {

        if (playerHistoryManager != null) {
            playerHistoryManager.save();
        }

        getLogger().info("UHCPlugin has been disabled!");
    }

    public DeadPlayerManager getDeadPlayerManager() {
        return deadPlayerManager;
    }

    public PlayerHistoryManager getPlayerHistoryManager() {
        return playerHistoryManager;
    }

    public HeadTracker getHeadTracker() {
        return headTracker;
    }
}