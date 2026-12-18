package com.mysticarts.mixin;

import com.mysticarts.ability.AbilityRegistry;
import com.mysticarts.ability.MonkAbility;
import com.mysticarts.ability.impl.BareHandsMining;
import com.mysticarts.level.MonkLevelManager;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Enables bare-hands harvesting and boosted mining speed for monks.
 */
@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {
    @Inject(method = "canHarvest", at = @At("HEAD"), cancellable = true)
    private void mysticarts$bareHandsHarvest(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getMainHandStack().isEmpty()
                && AbilityRegistry.hasAbility(player, MonkAbility.BARE_HANDS_MINING)
                && BareHandsMining.canHarvestBareHanded(state, MonkLevelManager.getLevel(player))) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getBlockBreakingSpeed", at = @At("RETURN"), cancellable = true)
    private void mysticarts$bareHandsSpeed(BlockState block, CallbackInfoReturnable<Float> cir) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getMainHandStack().isEmpty()
                && AbilityRegistry.hasAbility(player, MonkAbility.BARE_HANDS_MINING)) {
            float speed = cir.getReturnValue() * BareHandsMining.getSpeedMultiplier(MonkLevelManager.getLevel(player));
            cir.setReturnValue(speed);
        }
    }
}
