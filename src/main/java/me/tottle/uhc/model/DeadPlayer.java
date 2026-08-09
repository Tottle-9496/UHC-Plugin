package me.tottle.uhc.model;

import org.bukkit.Location;

import java.time.LocalDateTime;
import java.util.UUID;

public class DeadPlayer {

    private final UUID uuid;
    private final String name;
    private final LocalDateTime deathDate;

    private Location headLocation;

    public DeadPlayer(
            UUID uuid,
            String name,
            LocalDateTime deathDate,
            Location headLocation
    ) {
        this.uuid = uuid;
        this.name = name;
        this.deathDate = deathDate;
        this.headLocation = headLocation;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getDeathDate() {
        return deathDate;
    }

    public Location getHeadLocation() {
        return headLocation;
    }

    public void setHeadLocation(Location headLocation) {
        this.headLocation = headLocation;
    }
}