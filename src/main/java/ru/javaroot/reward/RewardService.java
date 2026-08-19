package ru.javaroot.reward;

import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.javaroot.config.Text;

public class RewardService {
    private final Text text;
    private final PointsReward points;

    public RewardService(Text text, PointsReward points) {
        this.text = text;
        this.points = points;
    }

    public boolean give(UUID winnerId, String reward, Map<String, String> values) {
        Integer amount = pointsAmount(reward);
        if (amount != null) {
            return points != null && points.give(winnerId, amount);
        }

        Player winner = Bukkit.getPlayer(winnerId);
        String command = text.render(reward, values, winner);
        if (command.startsWith("/")) {
            command = command.substring(1);
        }
        return !command.trim().isEmpty() && Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
    }

    public static Integer pointsAmount(String reward) {
        try {
            int amount = Integer.parseInt(reward.trim());
            return amount > 0 ? amount : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

}
