package com.mysticarts.mixin;

import com.mysticarts.ability.impl.SpiritualSight;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Client-side Spiritual Sight: outlines living creatures through walls at level 20.
 */
@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Shadow
    public ClientPlayerEntity player;

    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void mysticarts$spiritualSightOutline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (SpiritualSight.shouldHighlightEntity(this.player, entity)) {
            cir.setReturnValue(true);
        }
    }
}
