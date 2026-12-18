package com.mysticarts.ability.impl;

import com.mysticarts.ability.AbilityRegistry;
import com.mysticarts.ability.MonkAbility;
import com.mysticarts.level.MonkAttachments;
import com.mysticarts.level.MonkLevelManager;
import com.mysticarts.level.MonkTrial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.Collections;

/**
 * Level 9 ability: Short-range teleportation along the player's gaze with cooldown.
 */
public final class SpiritBlink {
    private SpiritBlink() {
    }

    public static long getCooldownTicks(int level) {
        return Math.max(40L, 140L - Math.max(0, level - 9) * 8L);
    }

    public static double getRange(int level) {
        return 8.0 + Math.max(0, level - 9) * 0.6;
    }

    public static void tryBlink(ServerPlayerEntity player) {
        int level = MonkLevelManager.getLevel(player);
        if (!AbilityRegistry.hasAbility(level, MonkAbility.SPIRIT_BLINK)) {
            return;
        }

        ServerWorld world = player.getServerWorld();
        long now = world.getTime();
        long readyTick = player.getAttachedOrCreate(MonkAttachments.SPIRIT_BLINK_READY_TICK);
        if (now < readyTick) {
            double remainingSec = (readyTick - now) / 20.0;
            player.sendMessage(
                Text.literal(String.format("Spirit Blink recharging (%.1fs)", remainingSec))
                    .formatted(Formatting.AQUA),
                true
            );
            return;
        }

        Vec3d eyePos = player.getEyePos();
        Vec3d lookVec = player.getRotationVec(1.0f).normalize();
        double range = getRange(level);
        Vec3d rayEnd = eyePos.add(lookVec.multiply(range));

        BlockHitResult hit = world.raycast(new RaycastContext(
            eyePos,
            rayEnd,
            RaycastContext.ShapeType.OUTLINE,
            RaycastContext.FluidHandling.NONE,
            player
        ));

        Vec3d candidate;
        if (hit.getType() == HitResult.Type.BLOCK) {
            candidate = hit.getPos().subtract(lookVec.multiply(0.8));
        } else {
            candidate = rayEnd;
        }

        // Lift slightly if standing near ground so feet don't clip into terrain
        double targetX = candidate.x;
        double targetY = Math.max(world.getBottomY() + 1.0, candidate.y - 0.5);
        double targetZ = candidate.z;

        if (!world.isSpaceEmpty(player, player.getBoundingBox().offset(
                targetX - player.getX(), targetY - player.getY(), targetZ - player.getZ()))) {
            targetY += 1.0;
            if (!world.isSpaceEmpty(player, player.getBoundingBox().offset(
                    targetX - player.getX(), targetY - player.getY(), targetZ - player.getZ()))) {
                player.sendMessage(Text.literal("Destination obstructed").formatted(Formatting.RED), true);
                return;
            }
        }

        world.spawnParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 16, 0.3, 0.5, 0.3, 0.08);
        player.teleport(world, targetX, targetY, targetZ, Collections.emptySet(), player.getYaw(), player.getPitch());
        player.fallDistance = 0.0f;
        player.setAttached(MonkAttachments.SPIRIT_BLINK_READY_TICK, now + getCooldownTicks(level));
        MonkLevelManager.advanceTrial(player, MonkTrial.BLINK_USES, 1);

        world.spawnParticles(ParticleTypes.PORTAL, targetX, targetY + 1.0, targetZ, 20, 0.3, 0.5, 0.3, 0.08);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8f, 1.2f);
    }
}
