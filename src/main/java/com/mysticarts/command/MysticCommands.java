package com.mysticarts.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mysticarts.ability.AbilityRegistry;
import com.mysticarts.ability.MonkAbility;
import com.mysticarts.level.MonkLevelManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Registers the /mystic command for viewing progression and managing monk levels.
 */
public final class MysticCommands {
    private MysticCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(
                CommandManager.literal("mystic")
                    .then(CommandManager.literal("status")
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            int level = MonkLevelManager.getLevel(player);
                            int qi = MonkLevelManager.getQi(player);
                            int req = MonkLevelManager.getQiRequiredForNextLevel(level);
                            String title = MonkLevelManager.getRankTitle(level);

                            ctx.getSource().sendFeedback(() -> Text.literal(
                                "Monk Level " + level + " (" + title + ") | Qi: " + qi +
                                (level < MonkLevelManager.MAX_LEVEL ? "/" + req : " (MAX)")
                            ).formatted(Formatting.GOLD), false);

                            for (MonkAbility ability : MonkAbility.values()) {
                                boolean unlocked = AbilityRegistry.hasAbility(level, ability);
                                Formatting color = unlocked ? Formatting.GREEN : Formatting.DARK_GRAY;
                                String prefix = unlocked ? "[Unlocked] " : "[Lv " + ability.getUnlockLevel() + "] ";
                                ctx.getSource().sendFeedback(() -> Text.literal(
                                    prefix + ability.getDisplayName() + " - " + ability.getDescription()
                                ).formatted(color), false);
                            }
                            return 1;
                        }))
                    .then(CommandManager.literal("setlevel")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("target", EntityArgumentType.player())
                            .then(CommandManager.argument("level", IntegerArgumentType.integer(
                                MonkLevelManager.MIN_LEVEL, MonkLevelManager.MAX_LEVEL))
                                .executes(ctx -> {
                                    ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                                    int level = IntegerArgumentType.getInteger(ctx, "level");
                                    MonkLevelManager.setLevel(target, level);
                                    ctx.getSource().sendFeedback(() -> Text.literal(
                                        "Set " + target.getName().getString() + "'s Monk Level to " + level
                                    ).formatted(Formatting.GREEN), true);
                                    return 1;
                                }))))
                    .then(CommandManager.literal("addqi")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("target", EntityArgumentType.player())
                            .then(CommandManager.argument("amount", IntegerArgumentType.integer(1, 100000))
                                .executes(ctx -> {
                                    ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                                    int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                    MonkLevelManager.addQi(target, amount);
                                    ctx.getSource().sendFeedback(() -> Text.literal(
                                        "Granted " + amount + " Qi to " + target.getName().getString()
                                    ).formatted(Formatting.GREEN), true);
                                    return 1;
                                }))))
            )
        );
    }
}
