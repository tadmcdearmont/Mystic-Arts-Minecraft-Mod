package com.mysticarts.ability.impl;

import net.minecraft.block.BlockState;
import net.minecraft.registry.tag.BlockTags;

/**
 * Level 1 ability: Mine blocks quickly and harvest ores with bare hands.
 */
public final class BareHandsMining {
    private BareHandsMining() {
    }

    public static float getSpeedMultiplier(int level) {
        return 2.5f + Math.max(0, level - 1) * 0.45f;
    }

    public static boolean canHarvestBareHanded(BlockState state, int level) {
        if (!state.isToolRequired()) {
            return true;
        }
        if (state.isIn(BlockTags.NEEDS_DIAMOND_TOOL)) {
            return level >= 7;
        }
        if (state.isIn(BlockTags.NEEDS_IRON_TOOL)) {
            return level >= 3;
        }
        return level >= 1;
    }
}
