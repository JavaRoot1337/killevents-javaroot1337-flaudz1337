package ru.javaroot.event;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import ru.javaroot.config.ConfigStore;
import ru.javaroot.config.Text;
import ru.javaroot.reward.RewardService;
import ru.javaroot.storage.HistoryDb;
import ru.javaroot.storage.HistoryEntry;
import ru.javaroot.ui.EventUi;

public class KillEventMgr {
    private final JavaPlugin plugin;
    private final ConfigStore files;
    private final Text text;
    private final HistoryDb history;
    private final RewardService rewards;
    private final EventUi ui;
    private EventSession session;
    private BukkitTask task;
    private long ticks;
    private long lastLocationTick;
    private Map<String, String> location = defaultLocation();
    private String previousWinner;

    public KillEventMgr(JavaPlugin plugin, ConfigStore files, Text text, HistoryDb history,
                        RewardService rewards, EventUi ui) {
        this.plugin = plugin;
        this.files = files;
        this.text = text;
        this.history = history;
        this.rewards = rewards;
        this.ui = ui;
        loadPreviousWinner();
        reload();
    }

    public void startTicker() {
        long period = Math.max(1L, files.config().getLong("event.tick-period"));
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, period, period);
    }

    public boolean active() {
        return session != null;
    }

    public EventSession session() {
        return session;
    }

    public String previousWinner() {
        return previousWinner;
    }

    public void reload() {
        ui.reload();
        if (session != null) {
            updateUi();
        }
    }

    public boolean start(Player target, String reward, long durationMillis) {
        if (session != null || target == null || reward == null || reward.trim().isEmpty()) {
            return false;
        }
        long now = System.currentTimeMillis();
        session = new EventSession(target.getUniqueId(), target.getName(), reward.trim(), now, durationMillis);
        updateLocation(target, true);
        Map<String, String> values = values(null);
        ui.show(bossbarText(), values, 1.0);
        ui.title("start", values);
        ui.sound("start");
        if (files.config().getBoolean("broadcast.start")) {
            text.broadcast("event-started", values);
        }
        return true;
    }

    public boolean addTime(long durationMillis) {
        if (session == null || session.state() == EventState.COMPLETED
                || session.state() == EventState.CANCELLED || session.state() == EventState.STOPPED) {
            return false;
        }
        session.addTime(durationMillis, System.currentTimeMillis());
        Map<String, String> values = values(null);
        values.put("added", files.formatDuration(durationMillis));
        ui.title("add", values);
        ui.sound("add");
        if (files.config().getBoolean("broadcast.add")) {
            text.broadcast("time-added", values);
        }
        return true;
    }

    public boolean stop() {
        if (session == null) {
            return false;
        }
        finish(EventState.STOPPED, null, null);
        return true;
    }

    public void targetDied(Player target) {
        if (!isTarget(target) || session.state() != EventState.ACTIVE) {
            return;
        }
        Player killer = target.getKiller();
        UUID winnerId = killer == null ? null : killer.getUniqueId();
        String winnerName = killer == null ? null : killer.getName();
        long now = System.currentTimeMillis();
        if (winnerId == null || winnerId.equals(session.targetId())) {
            winnerId = session.damageTracker().lastDamager(now, lastDamagerTimeout());
            winnerName = session.damageTracker().lastDamagerName(now, lastDamagerTimeout());
        }
        if (winnerId == null) {
            finish(EventState.CANCELLED, null, "no-winner");
            return;
        }
        finish(EventState.COMPLETED, winnerId, winnerName);
    }

    public void recordDamage(Player target, Player damager, double amount) {
        if (!isTarget(target) || session.state() != EventState.ACTIVE || damager.getUniqueId().equals(target.getUniqueId())) {
            return;
        }
        session.damageTracker().record(damager.getUniqueId(), damager.getName(), amount, System.currentTimeMillis());
    }

    public void targetQuit(Player target) {
        if (!isTarget(target) || session.state() != EventState.ACTIVE) {
            return;
        }
        session.pause(System.currentTimeMillis(), pauseGrace());
        Map<String, String> values = values(null);
        values.put("pause_left", files.formatDuration(session.pauseRemaining(System.currentTimeMillis())));
        text.broadcast("target-paused", values);
    }

    public void targetJoin(Player player) {
        if (!isTarget(player) || session.state() != EventState.PAUSED) {
            return;
        }
        session.resume(System.currentTimeMillis());
        updateLocation(player, true);
        text.broadcast("target-resumed", values(null));
    }

    public void playerJoin(Player player) {
        ui.join(player);
        targetJoin(player);
    }

    public void playerQuit(Player player) {
        ui.quit(player);
        targetQuit(player);
    }

    public String placeholder(String key, Player player) {
        if (session == null) {
            return "";
        }
        Map<String, String> values = values(null);
        String normalized = key.toLowerCase();
        if (normalized.equals("active")) {
            return "true";
        }
        if (normalized.equals("target")) {
            return session.targetName();
        }
        if (normalized.equals("reward")) {
            return rewardDisplay();
        }
        if (normalized.equals("time_left")) {
            return values.get("time_left");
        }
        if (normalized.equals("winner")) {
            return values.get("winner");
        }
        if (normalized.equals("last_damager")) {
            return values.get("last_damager");
        }
        if (normalized.equals("damage_leader")) {
            return values.get("damage_leader");
        }
        if (normalized.equals("previous_winner")) {
            return values.get("previous_winner");
        }
        return "";
    }

    public void close() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        if (session != null) {
            HistoryEntry entry = historyEntry(EventState.CANCELLED, null, null);
            history.recordSync(entry);
            session = null;
        }
        ui.close();
    }

    private void tick() {
        if (session == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (session.pauseExpired(now)) {
            finish(EventState.CANCELLED, null, "target-left");
            return;
        }
        if (session.expired(now)) {
            text.broadcast("event-expired", values(null));
            finish(EventState.CANCELLED, null, "expired");
            return;
        }
        if (session.state() == EventState.ACTIVE) {
            Player target = Bukkit.getPlayer(session.targetId());
            if (target != null && ticks - lastLocationTick >= locationUpdateTicks()) {
                updateLocation(target, false);
            }
        }
        updateUi();
        ticks++;
    }

    private void finish(EventState state, UUID winnerId, String winnerName) {
        EventSession finished = session;
        if (finished == null) {
            return;
        }
        String reason = state == EventState.CANCELLED ? winnerName : null;
        String actualWinnerName = state == EventState.COMPLETED ? winnerName : null;
        Map<String, String> values = values(actualWinnerName);
        values.put("reason", reason == null || "expired".equals(reason) ? "-" : files.displayReason(reason));
        if (state == EventState.COMPLETED && winnerId != null) {
            boolean rewarded = rewards.give(winnerId, finished.reward(), values);
            if (!rewarded && RewardService.pointsAmount(finished.reward()) != null) {
                Player winner = Bukkit.getPlayer(winnerId);
                if (winner != null) {
                    text.send(winner, "reward-unavailable");
                }
            }
            values.put("winner", actualWinnerName == null ? "-" : actualWinnerName);
            ui.title("complete", values);
            ui.sound("complete");
            if (files.config().getBoolean("broadcast.complete")) {
                text.broadcast("event-complete", values);
            }
            previousWinner = actualWinnerName;
        } else if (state == EventState.STOPPED) {
            text.broadcast("event-stopped", values);
        } else if (state == EventState.CANCELLED && !"expired".equals(reason)) {
            text.broadcast("event-cancelled", values);
        }
        finished.state(state);
        history.recordAsync(historyEntry(state, winnerId, actualWinnerName));
        ui.hide();
        session = null;
    }

    private HistoryEntry historyEntry(EventState state, UUID winnerId, String winnerName) {
        return new HistoryEntry(0L, session.targetId(), session.targetName(), winnerId, winnerName,
                session.reward(), state.name(), session.startedAt(), System.currentTimeMillis(),
                session.totalDurationMillis());
    }

    private boolean isTarget(Player player) {
        return session != null && player != null && session.targetId().equals(player.getUniqueId());
    }

    private void updateUi() {
        if (session == null) {
            return;
        }
        long remaining = session.remainingMillis(System.currentTimeMillis());
        double progress = session.totalDurationMillis() == 0L
                ? 0.0 : (double) remaining / session.totalDurationMillis();
        ui.refresh(bossbarText(), values(null), progress);
    }

    private void updateLocation(Player target, boolean force) {
        if (!force && ticks - lastLocationTick < locationUpdateTicks()) {
            return;
        }
        location = new HashMap<>();
        location.put("x", String.valueOf(target.getLocation().getBlockX()));
        location.put("y", String.valueOf(target.getLocation().getBlockY()));
        location.put("z", String.valueOf(target.getLocation().getBlockZ()));
        location.put("world", target.getWorld().getName());
        lastLocationTick = ticks;
    }

    private Map<String, String> values(String winnerName) {
        Map<String, String> values = new HashMap<>(location);
        long now = System.currentTimeMillis();
        values.put("target", session.targetName());
        values.put("reward", rewardDisplay());
        values.put("duration", files.formatDuration(session.totalDurationMillis()));
        values.put("time_left", files.formatDuration(session.remainingMillis(now)));
        values.put("winner", winnerName == null ? "-" : winnerName);
        values.put("last_damager", name(session.damageTracker().lastDamagerName(now, lastDamagerTimeout())));
        DamageTracker.DamageStats leader = session.damageTracker().leader();
        values.put("damage_leader", leader == null ? "-" : leader.playerName());
        values.put("previous_winner", previousWinner == null ? "-" : previousWinner);
        values.put("status", files.displayStatus(session.state().name()));
        return values;
    }

    private String bossbarText() {
        return files.config().getString("bossbar.text");
    }

    private long locationUpdateTicks() {
        return Math.max(1L, files.config().getLong("bossbar.update-location-ticks"));
    }

    private long lastDamagerTimeout() {
        return DurationParser.parseMillis(files.config().getString("event.last-damager-timeout"));
    }

    private long pauseGrace() {
        return DurationParser.parseMillis(files.config().getString("event.pause-grace"));
    }

    private String rewardDisplay() {
        Integer points = RewardService.pointsAmount(session.reward());
        return points == null ? session.reward() : points + " " + files.pointsLabel();
    }

    private String name(String value) {
        return value == null ? "-" : value;
    }

    private Map<String, String> defaultLocation() {
        Map<String, String> values = new HashMap<>();
        values.put("x", "-");
        values.put("y", "-");
        values.put("z", "-");
        values.put("world", "-");
        return values;
    }

    private void loadPreviousWinner() {
        try {
            previousWinner = history.latestWinner();
        } catch (SQLException exception) {
            plugin.getLogger().warning("[storage] Не удалось загрузить последнего победителя: " + exception.getMessage());
        }
    }
}
