package ru.javaroot.reward;

import java.util.UUID;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;

public class PlayerPointsReward implements PointsReward {
    private final PlayerPointsAPI api;

    public PlayerPointsReward() {
        PlayerPoints plugin = (PlayerPoints) Bukkit.getPluginManager().getPlugin("PlayerPoints");
        api = plugin == null ? null : plugin.getAPI();
    }

    @Override
    public boolean give(UUID playerId, int amount) {
        return api != null && api.give(playerId, amount);
    }
}
