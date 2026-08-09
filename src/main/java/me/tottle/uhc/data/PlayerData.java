package me.tottle.uhc.data;

import java.time.LocalDateTime;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private final String name;
    private final int joinNumber;
    private final LocalDateTime joinDate;

    private LocalDateTime deathDate;

    public PlayerData(
            UUID uuid,
            String name,
            int joinNumber,
            LocalDateTime joinDate
    ) {
        this.uuid = uuid;
        this.name = name;
        this.joinNumber = joinNumber;
        this.joinDate = joinDate;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public int getJoinNumber() {
        return joinNumber;
    }

    public LocalDateTime getJoinDate() {
        return joinDate;
    }

    public LocalDateTime getDeathDate() {
        return deathDate;
    }

    public void setDeathDate(LocalDateTime deathDate) {
        this.deathDate = deathDate;
    }
}