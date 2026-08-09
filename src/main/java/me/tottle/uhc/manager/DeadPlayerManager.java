package me.tottle.uhc.manager;

import me.tottle.uhc.model.DeadPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DeadPlayerManager {

    private final Map<UUID, DeadPlayer> deadPlayers = new HashMap<>();

    public void addDeadPlayer(DeadPlayer deadPlayer) {
        deadPlayers.put(deadPlayer.getUuid(), deadPlayer);
    }

    public void removeDeadPlayer(UUID uuid) {
        deadPlayers.remove(uuid);
    }

    public boolean isDead(UUID uuid) {
        return deadPlayers.containsKey(uuid);
    }

    public DeadPlayer getDeadPlayer(UUID uuid) {
        return deadPlayers.get(uuid);
    }

    public Map<UUID, DeadPlayer> getDeadPlayers() {
        return deadPlayers;
    }
    public void revivePlayer(UUID uuid) {
        deadPlayers.remove(uuid);
    }
}
