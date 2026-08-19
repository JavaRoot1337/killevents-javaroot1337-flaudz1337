package ru.javaroot.storage;

import java.util.UUID;

public class HistoryEntry {
    private final long id;
    private final UUID targetId;
    private final String targetName;
    private final UUID winnerId;
    private final String winnerName;
    private final String reward;
    private final String status;
    private final long startedAt;
    private final long endedAt;
    private final long durationMillis;

    public HistoryEntry(long id, UUID targetId, String targetName, UUID winnerId, String winnerName,
                        String reward, String status, long startedAt, long endedAt, long durationMillis) {
        this.id = id;
        this.targetId = targetId;
        this.targetName = targetName;
        this.winnerId = winnerId;
        this.winnerName = winnerName;
        this.reward = reward;
        this.status = status;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.durationMillis = durationMillis;
    }

    public long id() {
        return id;
    }

    public UUID targetId() {
        return targetId;
    }

    public String targetName() {
        return targetName;
    }

    public UUID winnerId() {
        return winnerId;
    }

    public String winnerName() {
        return winnerName;
    }

    public String reward() {
        return reward;
    }

    public String status() {
        return status;
    }

    public long startedAt() {
        return startedAt;
    }

    public long endedAt() {
        return endedAt;
    }

    public long durationMillis() {
        return durationMillis;
    }
}
