package com.mysticarts;

import com.mysticarts.hud.MonkLevelHUD;
import com.mysticarts.network.SpiritBlinkPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Client-only entrypoint for HUD rendering and ability keybindings.
 */
public class MysticArtsClient implements ClientModInitializer {
    private static KeyBinding spiritBlinkKey;
    private static KeyBinding toggleHudKey;

    @Override
    public void onInitializeClient() {
        spiritBlinkKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.mystic_arts_mod.spirit_blink",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.category.mystic_arts_mod.general"
        ));

        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.mystic_arts_mod.toggle_hud",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.category.mystic_arts_mod.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (spiritBlinkKey.wasPressed()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(new SpiritBlinkPayload());
                }
            }
            while (toggleHudKey.wasPressed()) {
                if (client.player != null) {
                    MonkLevelHUD.cycleMode(client.player);
                }
            }
        });

        HudRenderCallback.EVENT.register(MonkLevelHUD::render);
    }
}
