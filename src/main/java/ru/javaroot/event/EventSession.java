package ru.javaroot.event;

import java.util.UUID;

public class EventSession {
    private final UUID targetId;
    private final String targetName;
    private final String reward;
    private final long startedAt;
    private long totalDurationMillis;
    private final DamageTracker damageTracker = new DamageTracker();
    private EventState state = EventState.ACTIVE;
    private long endsAt;
    private long remainingAtPause;
    private long pauseDeadline;

    public EventSession(UUID targetId, String targetName, String reward, long startedAt, long durationMillis) {
        this.targetId = targetId;
        this.targetName = targetName;
        this.reward = reward;
        this.startedAt = startedAt;
        this.totalDurationMillis = durationMillis;
        this.endsAt = startedAt + durationMillis;
    }

    public UUID targetId() {
        return targetId;
    }

    public String targetName() {
        return targetName;
    }

    public String reward() {
        return reward;
    }

    public long startedAt() {
        return startedAt;
    }

    public long totalDurationMillis() {
        return totalDurationMillis;
    }

    public EventState state() {
        return state;
    }

    public void state(EventState state) {
        this.state = state;
    }

    public DamageTracker damageTracker() {
        return damageTracker;
    }

    public long remainingMillis(long now) {
        if (state == EventState.PAUSED) {
            return remainingAtPause;
        }
        return Math.max(0L, endsAt - now);
    }

    public boolean expired(long now) {
        return state == EventState.ACTIVE && now >= endsAt;
    }

    public boolean pauseExpired(long now) {
        return state == EventState.PAUSED && now >= pauseDeadline;
    }

    public long pauseRemaining(long now) {
        return Math.max(0L, pauseDeadline - now);
    }

    public void addTime(long millis, long now) {
        totalDurationMillis += millis;
        if (state == EventState.PAUSED) {
            remainingAtPause += millis;
        } else {
            endsAt = Math.max(now, endsAt) + millis;
        }
    }

    public void pause(long now, long graceMillis) {
        if (state != EventState.ACTIVE) {
            return;
        }
        remainingAtPause = Math.max(0L, endsAt - now);
        pauseDeadline = now + graceMillis;
        state = EventState.PAUSED;
    }

    public void resume(long now) {
        if (state != EventState.PAUSED) {
            return;
        }
        endsAt = now + remainingAtPause;
        state = EventState.ACTIVE;
    }
}
