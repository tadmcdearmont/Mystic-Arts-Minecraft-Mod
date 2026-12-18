package com.mysticarts.ability.impl;

import com.mysticarts.level.MonkLevelManager;
import com.mysticarts.level.MonkTrial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Level 16 ability: Regenerate health while standing completely still.
 */
public final class HealingMeditation {
    private static final double MAX_STILL_SPEED_SQ = 0.0004;

    private HealingMeditation() {
    }

    public static void tick(ServerPlayerEntity player, int level) {
        if (player.age % 20 != 0) {
            return;
        }
        if (!player.isAlive() || !player.isOnGround() || player.getHealth() >= player.getMaxHealth()) {
            return;
        }
        if (player.getVelocity().horizontalLengthSquared() >= MAX_STILL_SPEED_SQ) {
            return;
        }

        float healAmount = 0.5f + Math.max(0, level - 16) * 0.25f;
        float before = player.getHealth();
        player.heal(healAmount);
        int gained = Math.max(1, Math.round(player.getHealth() - before));
        MonkLevelManager.advanceTrial(player, MonkTrial.HEAL_MEDITATION, gained);
        player.getServerWorld().spawnParticles(
            ParticleTypes.HAPPY_VILLAGER,
            player.getX(),
            player.getY() + 1.0,
            player.getZ(),
            3,
            0.3,
            0.3,
            0.3,
            0.02
        );
    }
}
