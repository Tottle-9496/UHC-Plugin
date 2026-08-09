package me.tottle.uhc.manager;

import me.tottle.uhc.data.PlayerData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import me.tottle.uhc.UHCPlugin;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerHistoryManager {

    private final UHCPlugin plugin;
    private final Map<UUID, PlayerData> players = new HashMap<>();

    private File file;
    private YamlConfiguration data;

    public PlayerHistoryManager(UHCPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {

        file = new File(plugin.getDataFolder(), "players.yml");

        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create players.yml!");
                e.printStackTrace();
            }
        }

        data = YamlConfiguration.loadConfiguration(file);

        ConfigurationSection section = data.getConfigurationSection("players");

        if (section == null) {
            return;
        }

        for (String uuidString : section.getKeys(false)) {

            UUID uuid;

            try {
                uuid = UUID.fromString(uuidString);
            } catch (IllegalArgumentException e) {
                continue;
            }

            String path = "players." + uuidString;

            String name = data.getString(path + ".name");
            int joinNumber = data.getInt(path + ".join-number");

            String joinDateString = data.getString(path + ".join-date");

            if (name == null || joinDateString == null) {
                continue;
            }

            LocalDateTime joinDate = LocalDateTime.parse(joinDateString);

            PlayerData playerData = new PlayerData(
                    uuid,
                    name,
                    joinNumber,
                    joinDate
            );

            String deathDateString = data.getString(path + ".death-date");

            if (deathDateString != null) {
                playerData.setDeathDate(
                        LocalDateTime.parse(deathDateString)
                );
            }

            players.put(uuid, playerData);
        }
    }

    public PlayerData registerPlayer(UUID uuid, String name) {

        PlayerData existing = players.get(uuid);

        if (existing != null) {
            return existing;
        }

        int joinNumber = players.size() + 1;

        PlayerData playerData = new PlayerData(
                uuid,
                name,
                joinNumber,
                LocalDateTime.now()
        );

        players.put(uuid, playerData);

        save();

        return playerData;
    }

    public void setDeathDate(UUID uuid, LocalDateTime deathDate) {

        PlayerData playerData = players.get(uuid);

        if (playerData == null) {
            return;
        }

        playerData.setDeathDate(deathDate);

        save();
    }

    public PlayerData getPlayer(UUID uuid) {
        return players.get(uuid);
    }

    public Collection<PlayerData> getPlayers() {
        return players.values();
    }

    public void save() {

        if (data == null) {
            return;
        }

        data.set("players", null);

        for (PlayerData player : players.values()) {

            String path = "players." + player.getUuid();

            data.set(path + ".name", player.getName());
            data.set(path + ".join-number", player.getJoinNumber());
            data.set(
                    path + ".join-date",
                    player.getJoinDate().toString()
            );

            if (player.getDeathDate() != null) {
                data.set(
                        path + ".death-date",
                        player.getDeathDate().toString()
                );
            }
        }

        try {
            data.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save players.yml!");
            e.printStackTrace();
        }
    }
}