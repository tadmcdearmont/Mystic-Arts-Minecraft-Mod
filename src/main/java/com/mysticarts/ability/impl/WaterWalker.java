package com.mysticarts.ability.impl;

import com.mysticarts.ability.AbilityRegistry;
import com.mysticarts.ability.MonkAbility;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

/**
 * Level 3 ability: Walk across water surfaces when upright and not sneaking.
 */
public final class WaterWalker {
    private WaterWalker() {
    }

    public static boolean canWalkOnWaterSurface(PlayerEntity player, BlockPos fluidPos) {
        return AbilityRegistry.hasAbility(player, MonkAbility.WATER_WALKER)
            && !player.isSneaking()
            && !player.isTouchingWater()
            && player.getY() >= fluidPos.getY() + 0.85;
    }
}
