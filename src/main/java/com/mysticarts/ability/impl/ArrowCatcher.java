package com.mysticarts.ability.impl;

import com.mysticarts.level.MonkLevelManager;
import com.mysticarts.level.MonkTrial;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.List;

/**
 * Level 5 ability: Catch incoming arrows mid-flight.
 */
public final class ArrowCatcher {
    private ArrowCatcher() {
    }

    public static void tick(ServerPlayerEntity player, int level) {
        double radius = 2.5 + Math.max(0, level - 5) * 0.15;
        ServerWorld world = player.getServerWorld();

        List<PersistentProjectileEntity> projectiles = world.getEntitiesByClass(
            PersistentProjectileEntity.class,
            player.getBoundingBox().expand(radius),
            projectile -> projectile.isAlive()
                && !projectile.isOnGround()
                && projectile.getVelocity().lengthSquared() > 0.04
                && projectile.getOwner() != player
                && (projectile instanceof ArrowEntity || projectile instanceof SpectralArrowEntity)
        );

        for (PersistentProjectileEntity projectile : projectiles) {
            ItemStack caught = projectile instanceof SpectralArrowEntity
                ? new ItemStack(Items.SPECTRAL_ARROW)
                : new ItemStack(Items.ARROW);

            if (!player.getInventory().insertStack(caught)) {
                player.dropItem(caught, false);
            }
            projectile.discard();
            MonkLevelManager.advanceTrial(player, MonkTrial.CATCH_ARROWS, 1);
            MonkLevelManager.advanceTrial(player, MonkTrial.CATCH_MORE_ARROWS, 1);
            world.playSound(
                null,
                player.getBlockPos(),
                SoundEvents.ENTITY_ITEM_PICKUP,
                SoundCategory.PLAYERS,
                0.7f,
                1.4f
            );
        }
    }
}
