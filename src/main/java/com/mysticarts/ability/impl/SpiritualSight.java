package com.mysticarts.ability.impl;

import com.mysticarts.ability.AbilityRegistry;
import com.mysticarts.ability.MonkAbility;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Level 20 ability: Perceive living creatures through walls within spiritual range.
 */
public final class SpiritualSight {
    public static final double SIGHT_RANGE = 32.0;

    private SpiritualSight() {
    }

    public static boolean shouldHighlightEntity(PlayerEntity viewer, Entity target) {
        return viewer != null
            && target instanceof LivingEntity
            && target != viewer
            && AbilityRegistry.hasAbility(viewer, MonkAbility.SPIRITUAL_SIGHT)
            && viewer.squaredDistanceTo(target) <= SIGHT_RANGE * SIGHT_RANGE;
    }
}
