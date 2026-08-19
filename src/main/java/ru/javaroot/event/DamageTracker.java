package ru.javaroot.event;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DamageTracker {
    private final Map<UUID, DamageStats> damage = new HashMap<>();
    private UUID lastDamager;
    private String lastDamagerName;
    private long lastHitAt;

    public void record(UUID playerId, String playerName, double amount, long now) {
        DamageStats stats = damage.get(playerId);
        if (stats == null) {
            stats = new DamageStats(playerId, playerName, now);
            damage.put(playerId, stats);
        }
        stats.add(amount);
        lastDamager = playerId;
        lastDamagerName = playerName;
        lastHitAt = now;
    }

    public UUID lastDamager(long now, long timeout) {
        if (lastDamager == null || now - lastHitAt > timeout) {
            return null;
        }
        return lastDamager;
    }

    public String lastDamagerName(long now, long timeout) {
        return lastDamager(now, timeout) == null ? null : lastDamagerName;
    }

    public DamageStats leader() {
        DamageStats leader = null;
        for (DamageStats stats : damage.values()) {
            if (leader == null || stats.damage() > leader.damage()
                    || stats.damage() == leader.damage() && stats.firstHitAt() < leader.firstHitAt()) {
                leader = stats;
            }
        }
        return leader;
    }

    public static class DamageStats {
        private final UUID playerId;
        private final String playerName;
        private final long firstHitAt;
        private double damage;

        public DamageStats(UUID playerId, String playerName, long firstHitAt) {
            this.playerId = playerId;
            this.playerName = playerName;
            this.firstHitAt = firstHitAt;
        }

        private void add(double amount) {
            damage += amount;
        }

        public UUID playerId() {
            return playerId;
        }

        public String playerName() {
            return playerName;
        }

        public long firstHitAt() {
            return firstHitAt;
        }

        public double damage() {
            return damage;
        }
    }
}
