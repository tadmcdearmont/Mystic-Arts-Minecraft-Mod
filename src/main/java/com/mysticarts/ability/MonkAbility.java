package com.mysticarts.ability;

/**
 * All ten passive and active monk abilities unlocked across levels 1-20.
 */
public enum MonkAbility {
    BARE_HANDS_MINING("bare_hands_mining", 1, "Bare Hands Mining", "Mine blocks swiftly and harvest ores with bare hands"),
    WATER_WALKER("water_walker", 3, "Water Walker", "Walk across water surfaces while standing upright"),
    ARROW_CATCHER("arrow_catcher", 5, "Arrow Catcher", "Catch incoming arrows mid-flight"),
    CREEPER_CHARMER("creeper_charmer", 7, "Creeper Charmer", "Calm and slow nearby creepers"),
    SPIRIT_BLINK("spirit_blink", 9, "Spirit Blink", "Short-range teleportation along your gaze"),
    NATURAL_ARMOR("natural_armor", 12, "Natural Armor", "Innate spiritual armor protection"),
    SKELETON_STARE("skeleton_stare", 14, "Skeleton Stare", "Freeze skeletons while staring directly at them"),
    HEALING_MEDITATION("healing_meditation", 16, "Healing Meditation", "Regenerate health while standing still"),
    FIRE_AURA("fire_aura", 18, "Fire Aura", "Gain temporary fire resistance when burning"),
    SPIRITUAL_SIGHT("spiritual_sight", 20, "Spiritual Sight", "Sense living creatures through walls");

    private final String id;
    private final int unlockLevel;
    private final String displayName;
    private final String description;

    MonkAbility(String id, int unlockLevel, String displayName, String description) {
        this.id = id;
        this.unlockLevel = unlockLevel;
        this.displayName = displayName;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public int getUnlockLevel() {
        return unlockLevel;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
