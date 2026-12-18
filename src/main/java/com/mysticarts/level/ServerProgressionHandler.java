package com.mysticarts.level;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Grants Monk Qi through bare-handed mining, meditation, and defeating hostile mobs.
 */
public final class ServerProgressionHandler {
    private static final double MEDITATION_MAX_HORIZONTAL_SPEED_SQ = 0.0004;

    private ServerProgressionHandler() {
    }

    public static void init() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (player instanceof ServerPlayerEntity serverPlayer
                    && serverPlayer.getMainHandStack().isEmpty()) {
                int qiGain = computeBlockBreakQi(state);
                if (qiGain > 0) {
                    MonkLevelManager.addQi(serverPlayer, qiGain);
                }
            }
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (damageSource.getAttacker() instanceof ServerPlayerEntity serverPlayer
                    && entity instanceof HostileEntity) {
                int qiGain = serverPlayer.getMainHandStack().isEmpty() ? 18 : 10;
                MonkLevelManager.addQi(serverPlayer, qiGain);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (player.age % 20 == 0 && isMeditating(player)) {
                    MonkLevelManager.addQi(player, 2);
                }
            }
        });
    }

    private static boolean isMeditating(ServerPlayerEntity player) {
        return player.isAlive()
            && player.isOnGround()
            && player.isSneaking()
            && player.getMainHandStack().isEmpty()
            && player.getVelocity().horizontalLengthSquared() < MEDITATION_MAX_HORIZONTAL_SPEED_SQ;
    }

    private static int computeBlockBreakQi(BlockState state) {
        if (state.isAir()) {
            return 0;
        }
        if (state.isIn(BlockTags.NEEDS_DIAMOND_TOOL)) {
            return 8;
        }
        if (state.isIn(BlockTags.NEEDS_IRON_TOOL)) {
            return 4;
        }
        if (state.isIn(BlockTags.NEEDS_STONE_TOOL)) {
            return 2;
        }
        return 1;
    }
}
