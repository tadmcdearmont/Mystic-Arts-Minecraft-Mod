package com.mysticarts.ability;

import com.mysticarts.level.MonkLevelManager;
import net.minecraft.entity.player.PlayerEntity;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Maps progression levels to monk abilities and checks unlock state for players.
 */
public final class AbilityRegistry {
    private static final Map<MonkAbility, Integer> UNLOCK_LEVELS = new EnumMap<>(MonkAbility.class);

    static {
        for (MonkAbility ability : MonkAbility.values()) {
            UNLOCK_LEVELS.put(ability, ability.getUnlockLevel());
        }
    }

    private AbilityRegistry() {
    }

    public static boolean hasAbility(PlayerEntity player, MonkAbility ability) {
        return player != null && hasAbility(MonkLevelManager.getLevel(player), ability);
    }

    public static boolean hasAbility(int level, MonkAbility ability) {
        Integer unlockLevel = UNLOCK_LEVELS.get(ability);
        return unlockLevel != null && level >= unlockLevel;
    }

    public static Optional<MonkAbility> getAbilityUnlockedAt(int level) {
        for (MonkAbility ability : MonkAbility.values()) {
            if (ability.getUnlockLevel() == level) {
                return Optional.of(ability);
            }
        }
        return Optional.empty();
    }
}
