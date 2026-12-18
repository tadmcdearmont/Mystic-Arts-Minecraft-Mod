package com.mysticarts;

import com.mysticarts.ability.AbilityEvents;
import com.mysticarts.command.MysticCommands;
import com.mysticarts.level.MonkAttachments;
import com.mysticarts.level.ServerProgressionHandler;
import com.mysticarts.network.NetworkHandler;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entrypoint for Mystic Arts Mod.
 */
public class MysticArtsMod implements ModInitializer {
    public static final String MOD_ID = "mystic_arts_mod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        MonkAttachments.init();
        NetworkHandler.registerPayloads();
        NetworkHandler.registerServerReceivers();
        ServerProgressionHandler.init();
        AbilityEvents.register();
        MysticCommands.register();

        LOGGER.info("Mystic Arts Mod initialized.");
    }
}
