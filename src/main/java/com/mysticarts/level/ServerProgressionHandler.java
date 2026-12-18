package com.mysticarts.level;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tracks survival actions and advances active Monk Trials for each player.
 */
public final class ServerProgressionHandler {
    private static final double MEDITATION_MAX_HORIZONTAL_SPEED_SQ = 0.0004;

    private static final Map<UUID, double[]> LAST_POS = new HashMap<>();
    private static final Map<UUID, Double> DISTANCE_BUFFER = new HashMap<>();

    private ServerProgressionHandler() {
    }

    public static void init() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (player instanceof ServerPlayerEntity serverPlayer
                    && serverPlayer.getMainHandStack().isEmpty()) {
                handleBareHandBlockBreak(serverPlayer, state);
            }
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (damageSource.getAttacker() instanceof ServerPlayerEntity serverPlayer
                    && entity instanceof HostileEntity) {
                boolean bareHanded = serverPlayer.getMainHandStack().isEmpty();
                boolean unarmored = MonkLevelManager.isUnarmored(serverPlayer);

                if (bareHanded) {
                    MonkLevelManager.advanceTrial(serverPlayer, MonkTrial.SLAY_MOBS_BARE, 1);
                }
                if (unarmored) {
                    MonkLevelManager.advanceTrial(serverPlayer, MonkTrial.SLAY_UNARMORED, 1);
                }
                if (bareHanded && unarmored) {
                    MonkLevelManager.advanceTrial(serverPlayer, MonkTrial.MASTER_COMBAT, 1);
                }
            }
        });

        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
            if (entity instanceof ServerPlayerEntity serverPlayer && !blocked && damageTaken > 0.0f) {
                int endured = Math.max(1, Math.round(damageTaken));
                MonkLevelManager.advanceTrial(serverPlayer, MonkTrial.ENDURE_DAMAGE, endured);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.getPlayer().getUuid();
            LAST_POS.remove(id);
            DISTANCE_BUFFER.remove(id);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (!player.isAlive()) {
                    LAST_POS.remove(player.getUuid());
                    continue;
                }

                trackMovementTrials(player);

                if (player.age % 20 == 0 && isMeditating(player)) {
                    MonkLevelManager.advanceTrial(player, MonkTrial.MEDITATE_30, 1);
                    MonkLevelManager.advanceTrial(player, MonkTrial.MEDITATE_60, 1);
                }
            }
        });
    }

    private static void handleBareHandBlockBreak(ServerPlayerEntity player, BlockState state) {
        if (state.isIn(BlockTags.LOGS)) {
            MonkLevelManager.advanceTrial(player, MonkTrial.PUNCH_LOGS, 1);
        }
        if (state.isIn(BlockTags.BASE_STONE_OVERWORLD)) {
            MonkLevelManager.advanceTrial(player, MonkTrial.MINE_STONE, 1);
        }
        if (state.isIn(BlockTags.IRON_ORES) || state.isIn(BlockTags.COPPER_ORES)) {
            MonkLevelManager.advanceTrial(player, MonkTrial.MINE_IRON_COPPER, 1);
        }
        if (state.isIn(BlockTags.GOLD_ORES)
                || state.isIn(BlockTags.DIAMOND_ORES)
                || state.isIn(BlockTags.EMERALD_ORES)) {
            MonkLevelManager.advanceTrial(player, MonkTrial.MINE_RARE_ORES, 1);
        }
        if (state.isOf(Blocks.OBSIDIAN)
                || state.isOf(Blocks.CRYING_OBSIDIAN)
                || state.isOf(Blocks.ANCIENT_DEBRIS)) {
            MonkLevelManager.advanceTrial(player, MonkTrial.MINE_OBSIDIAN, 1);
        }
    }

    private static void trackMovementTrials(ServerPlayerEntity player) {
        UUID uuid = player.getUuid();
        double[] prev = LAST_POS.get(uuid);
        double x = player.getX();
        double z = player.getZ();
        LAST_POS.put(uuid, new double[]{x, z});

        if (prev == null) {
            return;
        }
        double dist = Math.hypot(x - prev[0], z - prev[1]);
        if (dist <= 0.0 || dist > 10.0) {
            return;
        }

        int level = MonkLevelManager.getLevel(player);
        if (level == MonkTrial.SPRINT_DISTANCE.getLevel() && player.isSprinting()) {
            accumulateDistance(player, MonkTrial.SPRINT_DISTANCE, dist);
        } else if (level == MonkTrial.WALK_ON_WATER.getLevel()
                && player.isOnGround()
                && !player.isTouchingWater()
                && player.getServerWorld().getFluidState(player.getBlockPos().down()).isIn(FluidTags.WATER)) {
            accumulateDistance(player, MonkTrial.WALK_ON_WATER, dist);
        } else {
            DISTANCE_BUFFER.remove(uuid);
        }
    }

    private static void accumulateDistance(ServerPlayerEntity player, MonkTrial trial, double delta) {
        UUID uuid = player.getUuid();
        double total = DISTANCE_BUFFER.getOrDefault(uuid, 0.0) + delta;
        int whole = (int) total;
        if (whole > 0) {
            MonkLevelManager.advanceTrial(player, trial, whole);
            total -= whole;
        }
        DISTANCE_BUFFER.put(uuid, total);
    }

    private static boolean isMeditating(ServerPlayerEntity player) {
        return player.isAlive()
            && player.isOnGround()
            && player.isSneaking()
            && player.getMainHandStack().isEmpty()
            && player.getVelocity().horizontalLengthSquared() < MEDITATION_MAX_HORIZONTAL_SPEED_SQ;
    }
}
