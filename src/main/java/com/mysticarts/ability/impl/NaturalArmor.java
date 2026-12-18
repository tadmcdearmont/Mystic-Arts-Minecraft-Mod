package com.mysticarts.ability.impl;

import com.mysticarts.MysticArtsMod;
import com.mysticarts.ability.AbilityRegistry;
import com.mysticarts.ability.MonkAbility;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * Level 12 ability: Progressive innate armor protection.
 */
public final class NaturalArmor {
    private static final Identifier ARMOR_MODIFIER_ID = MysticArtsMod.id("natural_armor");

    private NaturalArmor() {
    }

    public static double getBonusArmor(int level) {
        if (!AbilityRegistry.hasAbility(level, MonkAbility.NATURAL_ARMOR)) {
            return 0.0;
        }
        return 4.0 + (level - MonkAbility.NATURAL_ARMOR.getUnlockLevel());
    }

    public static void tick(ServerPlayerEntity player, int level) {
        if (player.age % 10 != 0) {
            return;
        }
        EntityAttributeInstance instance = player.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
        if (instance == null) {
            return;
        }

        instance.removeModifier(ARMOR_MODIFIER_ID);
        double bonus = getBonusArmor(level);
        if (bonus > 0.0) {
            instance.addTemporaryModifier(new EntityAttributeModifier(
                ARMOR_MODIFIER_ID,
                bonus,
                EntityAttributeModifier.Operation.ADD_VALUE
            ));
        }
    }
}
