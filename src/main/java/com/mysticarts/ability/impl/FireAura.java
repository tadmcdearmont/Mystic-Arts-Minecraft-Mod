package com.mysticarts.ability.impl;

import com.mysticarts.ability.AbilityRegistry;
import com.mysticarts.ability.MonkAbility;
import com.mysticarts.level.MonkAttachments;
import com.mysticarts.level.MonkLevelManager;
import com.mysticarts.level.MonkTrial;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

/**
 * Level 18 ability: Grants temporary fire resistance when taking fire damage.
 */
public final class FireAura {
    private static final int FIRE_RES_DURATION_TICKS = 200; // 10 seconds
    private static final long COOLDOWN_TICKS = 400L; // 20 seconds

    private FireAura() {
    }

    /**
     * @return false if fire damage was absorbed and Fire Resistance activated; true otherwise.
     */
    public static boolean allowFireDamage(ServerPlayerEntity player, DamageSource source) {
        if (!source.isIn(DamageTypeTags.IS_FIRE)) {
            return true;
        }
        int level = MonkLevelManager.getLevel(player);
        if (!AbilityRegistry.hasAbility(level, MonkAbility.FIRE_AURA)) {
            return true;
        }
        if (player.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) {
            return true;
        }

        ServerWorld world = player.getServerWorld();
        long now = world.getTime();
        long readyTick = player.getAttachedOrCreate(MonkAttachments.FIRE_AURA_READY_TICK);
        if (now < readyTick) {
            return true;
        }

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, FIRE_RES_DURATION_TICKS, 0, true, true, true));
        player.extinguish();
        player.setAttached(MonkAttachments.FIRE_AURA_READY_TICK, now + COOLDOWN_TICKS);
        MonkLevelManager.advanceTrial(player, MonkTrial.TRIGGER_FIRE_AURA, 1);
        world.playSound(
            null,
            player.getBlockPos(),
            SoundEvents.BLOCK_FIRE_EXTINGUISH,
            SoundCategory.PLAYERS,
            0.7f,
            1.2f
        );
        return false;
    }
}
