package com.mysticarts.network;

import com.mysticarts.MysticArtsMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

/**
 * Client-to-server payload requesting a Spirit Blink teleport.
 */
public record SpiritBlinkPayload() implements CustomPayload {
    public static final CustomPayload.Id<SpiritBlinkPayload> ID =
        new CustomPayload.Id<>(MysticArtsMod.id("spirit_blink"));

    public static final PacketCodec<RegistryByteBuf, SpiritBlinkPayload> CODEC =
        PacketCodec.unit(new SpiritBlinkPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
