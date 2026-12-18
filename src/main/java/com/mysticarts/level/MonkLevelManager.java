package com.mysticarts.level;

import com.mysticarts.ability.AbilityRegistry;
import com.mysticarts.ability.MonkAbility;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Optional;

/**
 * Reads and updates synced monk progression levels and active Monk Trial progress.
 */
public final class MonkLevelManager {
    public static final int MIN_LEVEL = 0;
    public static final int MAX_LEVEL = 20;

    private static final String[] RANK_TITLES = {
        "Human",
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

    public static int getTrialProgress(PlayerEntity player) {
        if (player == null) {
            return 0;
        }
        return Math.max(0, player.getAttachedOrCreate(MonkAttachments.MONK_TRIAL_PROGRESS));
    }

    public static Optional<MonkTrial> getCurrentTrial(PlayerEntity player) {
        int level = getLevel(player);
        if (level >= MAX_LEVEL) {
            return Optional.empty();
        }
        return MonkTrial.forLevel(level);
    }

    public static String getRankTitle(int level) {
        int clamped = Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, level));
        return RANK_TITLES[clamped];
    }

    public static boolean isUnarmored(PlayerEntity player) {
        for (ItemStack armor : player.getArmorItems()) {
            if (!armor.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static void setLevel(ServerPlayerEntity player, int level) {
        int clamped = Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, level));
        player.setAttached(MonkAttachments.MONK_LEVEL, clamped);
        player.setAttached(MonkAttachments.MONK_TRIAL_PROGRESS, 0);
    }

    public static void advanceTrial(ServerPlayerEntity player, MonkTrial expectedTrial, int amount) {
        if (amount <= 0) {
            return;
        }
        int level = getLevel(player);
        if (level >= MAX_LEVEL || level != expectedTrial.getLevel()) {
            return;
        }

        int target = expectedTrial.getTarget();
        int updated = getTrialProgress(player) + amount;

        if (updated >= target) {
            int newLevel = Math.min(MAX_LEVEL, level + 1);
            player.setAttached(MonkAttachments.MONK_LEVEL, newLevel);
            player.setAttached(MonkAttachments.MONK_TRIAL_PROGRESS, 0);
            notifyLevelUp(player, newLevel);
            player.getServerWorld().playSound(
                null,
                player.getBlockPos(),
                SoundEvents.ENTITY_PLAYER_LEVELUP,
                SoundCategory.PLAYERS,
                0.8f,
                1.1f
            );
        } else {
            player.setAttached(MonkAttachments.MONK_TRIAL_PROGRESS, updated);
        }
    }

    public static void completeCurrentTrial(ServerPlayerEntity player) {
        getCurrentTrial(player).ifPresent(trial -> advanceTrial(player, trial, trial.getTarget()));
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

        MonkTrial.forLevel(newLevel).ifPresent(nextTrial -> player.sendMessage(
            Text.translatable("mystic_arts_mod.next_trial", nextTrial.getDescription())
                .formatted(Formatting.AQUA),
            false
        ));
    }
}
