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
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;

import java.util.Optional;
import java.util.UUID;

/**
 * Renders the monk level, active Monk Trial progress bar, and Spirit Blink cooldown on the HUD
 * with smooth auto-fade and a cycleable display mode (Auto-Fade / Always On / Hidden).
 */
public final class MonkLevelHUD {
    public enum HudMode {
        AUTO_FADE("Auto-Fade"),
        ALWAYS_ON("Always On"),
        HIDDEN("Hidden");

        private final String label;

        HudMode(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public HudMode next() {
            HudMode[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }

    private static final int PADDING = 8;
    private static final int MIN_BAR_WIDTH = 130;
    private static final int BAR_HEIGHT = 4;
    private static final long HOLD_MS = 4500L;
    private static final long FADE_MS = 1000L;

    private static HudMode mode = HudMode.AUTO_FADE;
    private static UUID lastPlayerId;
    private static int lastLevel = -1;
    private static int lastProgress = -1;
    private static boolean lastBlinkCooldownActive = false;
    private static long lastActivityTimeMs = 0L;

    private MonkLevelHUD() {
    }

    public static void cycleMode(PlayerEntity player) {
        mode = mode.next();
        if (mode == HudMode.AUTO_FADE) {
            lastActivityTimeMs = Util.getMeasuringTimeMs();
        }
        player.sendMessage(
            Text.translatable("mystic_arts_mod.hud.mode_changed", mode.getLabel())
                .formatted(Formatting.AQUA),
            true
        );
    }

    public static void render(DrawContext drawContext, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null || client.options.hudHidden || client.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        int level = MonkLevelManager.getLevel(player);
        int progress = MonkLevelManager.getTrialProgress(player);
        boolean hasBlink = AbilityRegistry.hasAbility(level, MonkAbility.SPIRIT_BLINK);
        long remainingBlinkTicks = 0L;
        if (hasBlink && client.world != null) {
            long readyTick = player.getAttachedOrCreate(MonkAttachments.SPIRIT_BLINK_READY_TICK);
            remainingBlinkTicks = Math.max(0L, readyTick - client.world.getTime());
        }
        boolean blinkCooldownActive = remainingBlinkTicks > 0L;

        long nowMs = Util.getMeasuringTimeMs();
        UUID playerId = player.getUuid();
        if (!playerId.equals(lastPlayerId)
                || level != lastLevel
                || progress != lastProgress
                || blinkCooldownActive != lastBlinkCooldownActive) {
            lastPlayerId = playerId;
            lastLevel = level;
            lastProgress = progress;
            lastBlinkCooldownActive = blinkCooldownActive;
            lastActivityTimeMs = nowMs;
        }

        if (mode == HudMode.HIDDEN) {
            return;
        }

        float alpha = computeAlpha(nowMs);
        // Minecraft's TextRenderer treats alpha bytes <= 3 as 255, so stop just before that threshold.
        if (alpha < 0.04f) {
            return;
        }

        Optional<MonkTrial> currentTrial = MonkLevelManager.getCurrentTrial(player);
        String rankTitle = MonkLevelManager.getRankTitle(level);

        Text levelText = Text.translatable("mystic_arts_mod.hud.level", level, rankTitle);
        Text trialText = currentTrial
            .map(trial -> Text.translatable(
                "mystic_arts_mod.hud.trial",
                trial.getDescription(),
                Math.min(progress, trial.getTarget()),
                trial.getTarget()
            ))
            .orElseGet(() -> Text.literal("Max Enlightenment"));

        int textWidth = Math.max(
            MIN_BAR_WIDTH,
            Math.max(client.textRenderer.getWidth(levelText), client.textRenderer.getWidth(trialText))
        );

        int barWidth = textWidth;
        int boxWidth = textWidth + 10;
        int boxHeight = currentTrial.isPresent() ? 30 : 22;
        if (hasBlink) {
            boxHeight += 11;
        }

        drawContext.fill(PADDING - 4, PADDING - 4, PADDING + boxWidth, PADDING + boxHeight, withAlpha(0x70000000, alpha));
        drawContext.drawTextWithShadow(client.textRenderer, levelText, PADDING, PADDING, withAlpha(0xFFFFD700, alpha));

        int y = PADDING + 11;
        if (currentTrial.isPresent()) {
            MonkTrial trial = currentTrial.get();
            float ratio = Math.min(1.0f, (float) progress / (float) trial.getTarget());
            int filledWidth = Math.round(barWidth * ratio);

            drawContext.fill(PADDING, y, PADDING + barWidth, y + BAR_HEIGHT, withAlpha(0xFF333333, alpha));
            if (filledWidth > 0) {
                drawContext.fill(PADDING, y, PADDING + filledWidth, y + BAR_HEIGHT, withAlpha(0xFF55FFAA, alpha));
            }
            drawContext.drawTextWithShadow(client.textRenderer, trialText, PADDING, y + 6, withAlpha(0xFFE0E0E0, alpha));
            y += 17;
        } else {
            drawContext.drawTextWithShadow(client.textRenderer, trialText, PADDING, y, withAlpha(0xFF55FFAA, alpha));
            y += 11;
        }

        if (hasBlink) {
            String blinkLabel = remainingBlinkTicks == 0
                ? "Spirit Blink: Ready"
                : String.format("Spirit Blink: %.1fs", remainingBlinkTicks / 20.0);
            int color = remainingBlinkTicks == 0 ? 0xFF77DDFF : 0xFFAAAAAA;
            drawContext.drawTextWithShadow(client.textRenderer, Text.literal(blinkLabel), PADDING, y, withAlpha(color, alpha));
        }
    }

    private static float computeAlpha(long nowMs) {
        if (mode == HudMode.ALWAYS_ON) {
            return 1.0f;
        }
        long elapsed = nowMs - lastActivityTimeMs;
        if (elapsed < HOLD_MS) {
            return 1.0f;
        }
        long fadeElapsed = elapsed - HOLD_MS;
        if (fadeElapsed >= FADE_MS) {
            return 0.0f;
        }
        return 1.0f - ((float) fadeElapsed / (float) FADE_MS);
    }

    private static int withAlpha(int argb, float alpha) {
        int baseAlpha = (argb >>> 24) & 0xFF;
        int scaledAlpha = Math.max(0, Math.min(255, Math.round(baseAlpha * alpha)));
        return (scaledAlpha << 24) | (argb & 0x00FFFFFF);
    }
}
