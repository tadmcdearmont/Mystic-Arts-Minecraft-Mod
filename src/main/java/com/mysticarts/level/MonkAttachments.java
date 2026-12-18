package com.mysticarts.level;

import com.mojang.serialization.Codec;
import com.mysticarts.MysticArtsMod;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.PacketCodecs;

/**
 * Persistent, death-preserving, client-synced Fabric data attachments for monk progression.
 */
public final class MonkAttachments {
    public static final AttachmentType<Integer> MONK_LEVEL = AttachmentRegistry.create(
        MysticArtsMod.id("monk_level"),
        builder -> builder
            .initializer(() -> MonkLevelManager.MIN_LEVEL)
            .persistent(Codec.INT)
            .copyOnDeath()
            .syncWith(PacketCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly())
    );

    public static final AttachmentType<Integer> MONK_TRIAL_PROGRESS = AttachmentRegistry.create(
        MysticArtsMod.id("monk_trial_progress"),
        builder -> builder
            .initializer(() -> 0)
            .persistent(Codec.INT)
            .copyOnDeath()
            .syncWith(PacketCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly())
    );

    public static final AttachmentType<Long> SPIRIT_BLINK_READY_TICK = AttachmentRegistry.create(
        MysticArtsMod.id("spirit_blink_ready_tick"),
        builder -> builder
            .initializer(() -> 0L)
            .persistent(Codec.LONG)
            .copyOnDeath()
            .syncWith(PacketCodecs.VAR_LONG, AttachmentSyncPredicate.targetOnly())
    );

    public static final AttachmentType<Long> FIRE_AURA_READY_TICK = AttachmentRegistry.create(
        MysticArtsMod.id("fire_aura_ready_tick"),
        builder -> builder
            .initializer(() -> 0L)
            .persistent(Codec.LONG)
            .copyOnDeath()
    );

    private MonkAttachments() {
    }

    public static void init() {
        // Class loading triggers static AttachmentRegistry.create calls.
    }
}
