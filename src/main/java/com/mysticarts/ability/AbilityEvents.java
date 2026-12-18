package com.mysticarts.ability;

import com.mysticarts.ability.impl.ArrowCatcher;
import com.mysticarts.ability.impl.CreeperCharmer;
import com.mysticarts.ability.impl.FireAura;
import com.mysticarts.ability.impl.HealingMeditation;
import com.mysticarts.ability.impl.NaturalArmor;
import com.mysticarts.ability.impl.SkeletonStare;
import com.mysticarts.level.MonkLevelManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Registers Fabric server tick and entity combat/damage hooks for passive abilities.
 */
public final class AbilityEvents {
    private AbilityEvents() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (!player.isAlive()) {
                    continue;
                }
                int level = MonkLevelManager.getLevel(player);

                if (AbilityRegistry.hasAbility(level, MonkAbility.ARROW_CATCHER)) {
                    ArrowCatcher.tick(player, level);
                }
                if (AbilityRegistry.hasAbility(level, MonkAbility.CREEPER_CHARMER)) {
                    CreeperCharmer.tick(player, level);
                }
                if (AbilityRegistry.hasAbility(level, MonkAbility.SKELETON_STARE)) {
                    SkeletonStare.tick(player, level);
                }
                if (AbilityRegistry.hasAbility(level, MonkAbility.HEALING_MEDITATION)) {
                    HealingMeditation.tick(player, level);
                }
                NaturalArmor.tick(player, level);
            }
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player) {
                return FireAura.allowFireDamage(player, source);
            }
            return true;
        });
    }
}
