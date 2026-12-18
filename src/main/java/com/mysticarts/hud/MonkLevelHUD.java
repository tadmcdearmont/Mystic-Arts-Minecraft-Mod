package com.mysticarts.hud;

import com.mysticarts.ability.AbilityRegistry;
import com.mysticarts.ability.MonkAbility;
import com.mysticarts.level.MonkAttachments;
import com.mysticarts.level.MonkLevelManager;
import com.mysticarts.level.MonkTrial;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

import java.util.Optional;

/**
 * Renders the monk level, active Monk Trial progress bar, and Spirit Blink cooldown on the HUD.
 */
public final class MonkLevelHUD {
    private static final int PADDING = 8;
    private static final int BAR_WIDTH = 120;
    private static final int BAR_HEIGHT = 4;

    private MonkLevelHUD() {
    }

    public static void render(DrawContext drawContext, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null || client.options.hudHidden || client.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        int level = MonkLevelManager.getLevel(player);
        int progress = MonkLevelManager.getTrialProgress(player);
        Optional<MonkTrial> currentTrial = MonkLevelManager.getCurrentTrial(player);
        String rankTitle = MonkLevelManager.getRankTitle(level);

        Text levelText = Text.translatable("mystic_arts_mod.hud.level", level, rankTitle);
        Text trialText = currentTrial
            .map(trial -> Text.translatable(
                "mystic_arts_mod.hud.trial",
                trial.getShortLabel(),
                Math.min(progress, trial.getTarget()),
                trial.getTarget()
            ))
            .orElseGet(() -> Text.literal("Max Enlightenment"));

        int textWidth = Math.max(
            BAR_WIDTH,
            Math.max(client.textRenderer.getWidth(levelText), client.textRenderer.getWidth(trialText))
        );

        int boxWidth = textWidth + 10;
        int boxHeight = currentTrial.isPresent() ? 30 : 22;
        if (AbilityRegistry.hasAbility(level, MonkAbility.SPIRIT_BLINK)) {
            boxHeight += 11;
        }

        drawContext.fill(PADDING - 4, PADDING - 4, PADDING + boxWidth, PADDING + boxHeight, 0x70000000);
        drawContext.drawTextWithShadow(client.textRenderer, levelText, PADDING, PADDING, 0xFFFFD700);

        int y = PADDING + 11;
        if (currentTrial.isPresent()) {
            MonkTrial trial = currentTrial.get();
            float ratio = Math.min(1.0f, (float) progress / (float) trial.getTarget());
            int filledWidth = Math.round(BAR_WIDTH * ratio);

            drawContext.fill(PADDING, y, PADDING + BAR_WIDTH, y + BAR_HEIGHT, 0xFF333333);
            if (filledWidth > 0) {
                drawContext.fill(PADDING, y, PADDING + filledWidth, y + BAR_HEIGHT, 0xFF55FFAA);
            }
            drawContext.drawTextWithShadow(client.textRenderer, trialText, PADDING, y + 6, 0xFFE0E0E0);
            y += 17;
        } else {
            drawContext.drawTextWithShadow(client.textRenderer, trialText, PADDING, y, 0xFF55FFAA);
            y += 11;
        }

        if (AbilityRegistry.hasAbility(level, MonkAbility.SPIRIT_BLINK) && client.world != null) {
            long readyTick = player.getAttachedOrCreate(MonkAttachments.SPIRIT_BLINK_READY_TICK);
            long remainingTicks = Math.max(0L, readyTick - client.world.getTime());
            String blinkLabel = remainingTicks == 0
                ? "Spirit Blink: Ready"
                : String.format("Spirit Blink: %.1fs", remainingTicks / 20.0);
            int color = remainingTicks == 0 ? 0xFF77DDFF : 0xFFAAAAAA;
            drawContext.drawTextWithShadow(client.textRenderer, Text.literal(blinkLabel), PADDING, y, color);
        }
    }
}
