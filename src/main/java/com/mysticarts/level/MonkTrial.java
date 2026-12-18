package com.mysticarts.level;

import java.util.Optional;

/**
 * Per-level Monk Trials required to advance from level N to N + 1 (starting at Level 0).
 */
public enum MonkTrial {
    PUNCH_LOGS(0, 5, "Punch Logs", "Break 5 logs bare-handed"),
    MINE_STONE(1, 20, "Break Stone", "Mine 20 stone bare-handed"),
    SPRINT_DISTANCE(2, 200, "Sprint", "Sprint 200 blocks"),
    WALK_ON_WATER(3, 150, "Water Walk", "Walk 150 blocks across water"),
    MINE_IRON_COPPER(4, 15, "Mine Metal", "Mine 15 iron or copper ore bare-handed"),
    CATCH_ARROWS(5, 3, "Catch Arrows", "Catch 3 incoming arrows mid-flight"),
    SLAY_MOBS_BARE(6, 10, "Bare Combat", "Defeat 10 hostile mobs bare-handed"),
    CHARM_CREEPERS(7, 5, "Calm Creepers", "Calm 5 creepers with Creeper Charmer"),
    MEDITATE_30(8, 30, "Meditate", "Sneak still empty-handed for 30s"),
    BLINK_USES(9, 10, "Spirit Blink", "Use Spirit Blink 10 times"),
    MINE_RARE_ORES(10, 8, "Rare Ores", "Mine 8 gold, diamond, or emerald ore bare-handed"),
    ENDURE_DAMAGE(11, 100, "Endurance", "Survive 100 points of damage"),
    SLAY_UNARMORED(12, 15, "Unarmored", "Defeat 15 hostile mobs without armor"),
    CATCH_MORE_ARROWS(13, 5, "Arrow Master", "Catch 5 more arrows mid-flight"),
    FREEZE_SKELETONS(14, 5, "Skeleton Stare", "Freeze 5 skeletons with your gaze"),
    MEDITATE_60(15, 60, "Deep Stillness", "Sneak still empty-handed for 60s"),
    HEAL_MEDITATION(16, 20, "Inner Healing", "Heal 20 HP through Healing Meditation"),
    MINE_OBSIDIAN(17, 5, "Break Obsidian", "Mine 5 obsidian or ancient debris bare-handed"),
    TRIGGER_FIRE_AURA(18, 2, "Fire Trial", "Trigger Fire Aura 2 times"),
    MASTER_COMBAT(19, 25, "Master Trial", "Defeat 25 monsters bare-handed and unarmored");

    private final int level;
    private final int target;
    private final String shortLabel;
    private final String description;

    MonkTrial(int level, int target, String shortLabel, String description) {
        this.level = level;
        this.target = target;
        this.shortLabel = shortLabel;
        this.description = description;
    }

    public int getLevel() {
        return level;
    }

    public int getTarget() {
        return target;
    }

    public String getShortLabel() {
        return shortLabel;
    }

    public String getDescription() {
        return description;
    }

    public static Optional<MonkTrial> forLevel(int level) {
        for (MonkTrial trial : values()) {
            if (trial.level == level) {
                return Optional.of(trial);
            }
        }
        return Optional.empty();
    }
}
