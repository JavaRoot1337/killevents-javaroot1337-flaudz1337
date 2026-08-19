package ru.javaroot.reward;

import java.util.UUID;

public interface PointsReward {
    boolean give(UUID playerId, int amount);
}
