package com.mysticarts.level;

import com.mysticarts.ability.AbilityRegistry;
import com.mysticarts.ability.MonkAbility;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Optional;

/**
 * Reads and updates synced monk progression levels and Qi experience.
 */
public final class MonkLevelManager {
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 20;

    private static final String[] RANK_TITLES = {
        "Initiate", "Novice", "Apprentice", "Disciple", "Acolyte",
        "Meditator", "Practitioner", "Monk", "Guardian", "Sentinel",
        "Adept", "Master", "Elder", "Sage", "Mystic",
        "Ascendant", "Transcendent", "Ethereal", "Celestial", "Enlightened"
    };

    private MonkLevelManager() {
    }

    public static int getLevel(PlayerEntity player) {
        if (player == null) {
            return MIN_LEVEL;
        }
        int raw = player.getAttachedOrCreate(MonkAttachments.MONK_LEVEL);
        return Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, raw));
    }

    public static int getQi(PlayerEntity player) {
        if (player == null) {
            return 0;
        }
        return Math.max(0, player.getAttachedOrCreate(MonkAttachments.MONK_QI));
    }

    public static int getQiRequiredForNextLevel(int currentLevel) {
        if (currentLevel >= MAX_LEVEL) {
            return 0;
        }
        return 100 + (currentLevel - 1) * 75;
    }

    public static String getRankTitle(int level) {
        int clamped = Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, level));
        return RANK_TITLES[clamped - 1];
    }

    public static void setLevel(ServerPlayerEntity player, int level) {
        int clamped = Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, level));
        player.setAttached(MonkAttachments.MONK_LEVEL, clamped);
        player.setAttached(MonkAttachments.MONK_QI, 0);
    }

    public static void addQi(ServerPlayerEntity player, int amount) {
        if (amount <= 0) {
            return;
        }
        int level = getLevel(player);
        if (level >= MAX_LEVEL) {
            return;
        }

        int qi = getQi(player) + amount;
        boolean leveledUp = false;

        while (level < MAX_LEVEL) {
            int required = getQiRequiredForNextLevel(level);
            if (qi < required) {
                break;
            }
            qi -= required;
            level++;
            leveledUp = true;
            notifyLevelUp(player, level);
        }

        if (level >= MAX_LEVEL) {
            qi = 0;
        }

        player.setAttached(MonkAttachments.MONK_LEVEL, level);
        player.setAttached(MonkAttachments.MONK_QI, qi);

        if (leveledUp) {
            player.getServerWorld().playSound(
                null,
                player.getBlockPos(),
                SoundEvents.ENTITY_PLAYER_LEVELUP,
                SoundCategory.PLAYERS,
                0.8f,
                1.1f
            );
        }
    }

    private static void notifyLevelUp(ServerPlayerEntity player, int newLevel) {
        player.sendMessage(
            Text.translatable("mystic_arts_mod.level_up", newLevel, getRankTitle(newLevel))
                .formatted(Formatting.GOLD, Formatting.BOLD),
            false
        );

        Optional<MonkAbility> unlocked = AbilityRegistry.getAbilityUnlockedAt(newLevel);
        unlocked.ifPresent(ability -> player.sendMessage(
            Text.translatable("mystic_arts_mod.ability_unlocked", ability.getDisplayName())
                .formatted(Formatting.GREEN),
            false
        ));
    }
}
