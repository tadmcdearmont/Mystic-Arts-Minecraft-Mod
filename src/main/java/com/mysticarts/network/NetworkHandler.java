package com.mysticarts.network;

import com.mysticarts.ability.impl.SpiritBlink;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Registers custom network payloads and server-side receivers.
 */
public final class NetworkHandler {
    private NetworkHandler() {
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.playC2S().register(SpiritBlinkPayload.ID, SpiritBlinkPayload.CODEC);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(SpiritBlinkPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> SpiritBlink.tryBlink(player));
        });
    }
}
