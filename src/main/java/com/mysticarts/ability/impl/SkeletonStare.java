package com.mysticarts.ability.impl;

import com.mysticarts.level.MonkLevelManager;
import com.mysticarts.level.MonkTrial;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.AbstractSkeletonEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/**
 * Level 14 ability: Freeze skeletons while looking directly at them.
 */
public final class SkeletonStare {
    private static final double STARE_RANGE = 16.0;
    private static final double MIN_LOOK_DOT = 0.92;

    private SkeletonStare() {
    }

    public static void tick(ServerPlayerEntity player, int level) {
        if (player.age % 4 != 0) {
            return;
        }
        ServerWorld world = player.getServerWorld();
        Vec3d eyePos = player.getEyePos();
        Vec3d lookVec = player.getRotationVec(1.0f).normalize();

        List<AbstractSkeletonEntity> skeletons = world.getEntitiesByClass(
            AbstractSkeletonEntity.class,
            player.getBoundingBox().expand(STARE_RANGE),
            AbstractSkeletonEntity::isAlive
        );

        for (AbstractSkeletonEntity skeleton : skeletons) {
            Vec3d toTarget = skeleton.getEyePos().subtract(eyePos);
            double lenSq = toTarget.lengthSquared();
            if (lenSq < 0.001) {
                continue;
            }
            double dot = lookVec.dotProduct(toTarget.normalize());
            if (dot >= MIN_LOOK_DOT && player.canSee(skeleton)) {
                if (!skeleton.hasStatusEffect(StatusEffects.SLOWNESS)) {
                    MonkLevelManager.advanceTrial(player, MonkTrial.FREEZE_SKELETONS, 1);
                }
                skeleton.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 15, 6, true, false, false));
                skeleton.setTarget(null);
            }
        }
    }
}
