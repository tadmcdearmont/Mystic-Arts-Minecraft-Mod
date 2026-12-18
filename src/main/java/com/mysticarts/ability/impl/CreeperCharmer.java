package com.mysticarts.ability.impl;

import com.mysticarts.level.MonkLevelManager;
import com.mysticarts.level.MonkTrial;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.List;

/**
 * Level 7 ability: Calm and slow creepers near the monk.
 */
public final class CreeperCharmer {
    private CreeperCharmer() {
    }

    public static void tick(ServerPlayerEntity player, int level) {
        if (player.age % 5 != 0) {
            return;
        }
        double radius = 8.0 + Math.max(0, level - 7) * 0.4;
        int slownessAmplifier = level >= 14 ? 2 : 1;
        ServerWorld world = player.getServerWorld();

        List<CreeperEntity> creepers = world.getEntitiesByClass(
            CreeperEntity.class,
            player.getBoundingBox().expand(radius),
            CreeperEntity::isAlive
        );

        for (CreeperEntity creeper : creepers) {
            if (!creeper.hasStatusEffect(StatusEffects.SLOWNESS)) {
                MonkLevelManager.advanceTrial(player, MonkTrial.CHARM_CREEPERS, 1);
            }
            creeper.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 20, slownessAmplifier, true, false, false));
            creeper.setFuseSpeed(-1);
        }
    }
}
