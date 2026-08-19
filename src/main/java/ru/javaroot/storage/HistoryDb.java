// class helped by friend who programmer
package ru.javaroot.storage;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class HistoryDb {
    private final JavaPlugin plugin;
    private final File file;

    public HistoryDb(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "history.db");
    }

    public void initialize() throws SQLException {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            throw new SQLException("Cannot create plugin data folder");
        }
        try (Connection connection = open(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS kill_events ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "target_uuid TEXT NOT NULL,"
                    + "target_name TEXT NOT NULL,"
                    + "winner_uuid TEXT,"
                    + "winner_name TEXT,"
                    + "reward TEXT NOT NULL,"
                    + "status TEXT NOT NULL,"
                    + "started_at INTEGER NOT NULL,"
                    + "ended_at INTEGER NOT NULL,"
                    + "duration_millis INTEGER NOT NULL"
                    + ")");
        }
    }

    public void recordAsync(HistoryEntry entry) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                record(entry);
            } catch (SQLException exception) {
                plugin.getLogger().warning("[storage] Не удалось сохранить историю: " + exception.getMessage());
            }
        });
    }

    public void recordSync(HistoryEntry entry) {
        try {
            record(entry);
        } catch (SQLException exception) {
            plugin.getLogger().warning("[storage] Не удалось сохранить историю: " + exception.getMessage());
        }
    }

    public void readPageAsync(int page, int pageSize, Consumer<List<HistoryEntry>> callback,
                              Consumer<Exception> errorCallback) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                List<HistoryEntry> entries = readPage(page, pageSize);
                Bukkit.getScheduler().runTask(plugin, () -> callback.accept(entries));
            } catch (Exception exception) {
                Bukkit.getScheduler().runTask(plugin, () -> errorCallback.accept(exception));
            }
        });
    }

    public String latestWinner() throws SQLException {
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(
                "SELECT winner_name FROM kill_events WHERE winner_name IS NOT NULL ORDER BY id DESC LIMIT 1")) {
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString(1) : null;
            }
        }
    }

    private List<HistoryEntry> readPage(int page, int pageSize) throws SQLException {
        int offset = Math.max(0, page - 1) * pageSize;
        List<HistoryEntry> entries = new ArrayList<>();
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(
                "SELECT id, target_uuid, target_name, winner_uuid, winner_name, reward, status, started_at, ended_at, "
                        + "duration_millis FROM kill_events ORDER BY id DESC LIMIT ? OFFSET ?")) {
            statement.setInt(1, pageSize);
            statement.setInt(2, offset);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    entries.add(new HistoryEntry(
                            result.getLong("id"),
                            UUID.fromString(result.getString("target_uuid")),
                            result.getString("target_name"),
                            uuid(result.getString("winner_uuid")),
                            result.getString("winner_name"),
                            result.getString("reward"),
                            result.getString("status"),
                            result.getLong("started_at"),
                            result.getLong("ended_at"),
                            result.getLong("duration_millis")));
                }
            }
        }
        return entries;
    }

    private void record(HistoryEntry entry) throws SQLException {
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO kill_events (target_uuid, target_name, winner_uuid, winner_name, reward, status, "
                        + "started_at, ended_at, duration_millis) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, entry.targetId().toString());
            statement.setString(2, entry.targetName());
            statement.setString(3, entry.winnerId() == null ? null : entry.winnerId().toString());
            statement.setString(4, entry.winnerName());
            statement.setString(5, entry.reward());
            statement.setString(6, entry.status());
            statement.setLong(7, entry.startedAt());
            statement.setLong(8, entry.endedAt());
            statement.setLong(9, entry.durationMillis());
            statement.executeUpdate();
        }
    }

    private Connection open() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
    }

    private static UUID uuid(String value) {
        return value == null ? null : UUID.fromString(value);
    }
}
