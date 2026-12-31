# Mystic Arts Mod

A spiritual progression mod for Minecraft 1.21.1 (Fabric) inspired by the classic Monk Mod. Start at Level 0 as a Human, punch 5 logs bare-handed to awaken your first monk level, and complete 20 Monk Trials to unlock all supernatural abilities.

## Features

- Levels 0–20 monk progression (persisted across restarts and death)
- 20 unique per-level Monk Trials (starting with punching 5 logs bare-handed for Level 1)
- 10 abilities unlocked at key progression milestones
- HUD overlay displaying monk rank, active trial instruction/progress bar (auto-fades after inactivity; press `H` to cycle Auto-Fade / Always On / Hidden), and Spirit Blink cooldown
- `/mystic status`, `/mystic setlevel <player> <0-20>`, and `/mystic completetrial <player>` commands

## Abilities

| Level | Ability | Description |
|-------|---------|-------------|
| 1 | Bare Hands Mining | Mine faster and harvest stone/ores with bare hands |
| 3 | Water Walker | Walk on water surfaces (sneak to dive) |
| 5 | Arrow Catcher | Catch incoming arrows mid-flight |
| 7 | Creeper Charmer | Creepers slow down and pause their fuse near you |
| 9 | Spirit Blink | Short-range gaze teleport (`V` keybind by default) |
| 12 | Natural Armor | Progressive innate armor bonus |
| 14 | Skeleton Stare | Freeze skeletons while looking directly at them |
| 16 | Healing Meditation | Regenerate health while standing still |
| 18 | Fire Aura | Gain temporary fire resistance when hit by fire |
| 20 | Spiritual Sight | Sense living creatures through walls |

## Building

Requires Java 21 and Gradle 8.8+ (Gradle 8.10.2 is configured in CI).

```bash
gradle build
```

The built mod `.jar` is output to `build/libs/`.

## GitHub Actions CI

Pushing to `main` (or triggering the workflow manually) automatically builds the mod on `ubuntu-latest` via `.github/workflows/build.yml` and uploads the compiled `.jar` artifacts.

## Requirements

- Minecraft 1.21.1
- Fabric Loader >= 0.16.10
- Fabric API (`0.114.0+1.21.1`+)
- Java 21

## License

MIT License - see [LICENSE](LICENSE).
