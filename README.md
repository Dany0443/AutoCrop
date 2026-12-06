# AutoCrop

A client-side Fabric mod that replants mature crops you break and optionally harvests nearby crops automatically.

AutoCrop **[1.5.1](https://github.com/Dany0443/AutoCrop/releases/tag/v1.5.1)** targets **Minecraft 1.17.1, 1.19.4, 1.20.6, 1.21.11, 26.1, 26.2, and 26.3**. Each version is maintained and built from its own named branch. `main` contains only the latest Minecraft implementation (26.3). All other Minecraft versions are legacy and remain on their historical branches.

## Install and start farming

1. Choose the AutoCrop jar matching your Minecraft version from GitHub Releases. GitHub Actions also provides development jars under each successful build's **Artifacts** section.
2. Install Fabric Loader **0.20.1 or newer**, Fabric API, Cloth Config, and ModMenu for that same Minecraft version. Use **Java 17** for 1.17.1/1.19.4, **Java 21** for 1.20.6, and **Java 25** for 1.21.11/26.x.
3. Put the mod jars in your instance's `mods` folder and launch Minecraft.
4. Open **Mods → AutoCrop → Configure**, choose a **Harvest mode**, then save.
5. Optionally assign **Cycle Harvest Mode** under **Options → Controls → Key Binds → AutoCrop**. It starts unbound to avoid key conflicts. The AutoCrop config menu shows a notice until you assign it; hover over the notice for directions.

**Max is the default preset, with Manual tuning off.** Keep the appropriate seeds, carrots, or potatoes in your hotbar or main inventory. AutoCrop harvests and replants fully grown wheat, carrots, potatoes, and beetroot nearby.

## Harvest mode and Manual tuning

**Harvest mode has exactly two choices:**

| Mode | What it does |
|---|---|
| **Max** | Fastest available automatic timing and largest harvest batches. |
| **Server (safe)** | Automatic harvesting in single-crop batches, with a 10-tick harvest cooldown and a 3-tick replant delay. |

Both modes automatically harvest and replant. Server (safe) is the conservative preset; it is not a guarantee that a server allows the mod or its automation. Neither preset plants unrelated empty plots.

The main menu also has an **Enable AutoCrop** switch, **Refill seeds for me**, and **Manual tuning**. Turn **Manual tuning** on to reveal the **Manual settings** menu. The preset selector is disabled while manual tuning is active.

Manual settings let you choose automatic harvesting or replant-only behavior, then adjust replant delay, harvest interval, batch size, missed-replant recovery, retry timing, and empty-plot planting. Turn Manual tuning off to return to the selected Max or Server preset.

Missed-replant recovery works in both automatic and manual replanting modes. It remembers the exact broken position and its seed while you collect seeds, move back into reach, or remove a temporary obstruction. Recent placements are watched for 20 ticks (normally one second) to catch server rollbacks. Records are limited to 2,048 missed spots and cleared when you disable the mod, change behavior, disconnect, or change worlds.

Changes apply only when you save; cancelling leaves live settings unchanged. Existing configurations that do not match a preset automatically open with Manual tuning enabled, preserving their values. Turning AutoCrop off remembers the previous behavior and tuning for when you enable it again.

The mode-cycle keybind still cycles Off → replant-only → automatic. Replant-only behavior replants crops you break yourself, including retries when Remember missed replants is enabled.

Automation pauses while a menu or loading overlay is open, or the game is paused. Pending crop positions are retained until you resume playing.

**Auto-refill seeds** can swap seeds from your main inventory into the hotbar. It prefers an empty slot; if the hotbar is full, it swaps with the selected slot and moves that item into your inventory. A refill must leave the required seed in that slot before AutoCrop attempts planting.

**Remember missed replants** retries failed replants in both manual and automatic modes. Turning it off clears remembered positions and cancels queued recovery attempts; fresh crops you break yourself still replant. Queues are also cleared when changing modes, worlds, player sessions, or disconnecting.

**Fill empty farm plots** is a separate option, **off by default**. With automatic mode and remembered replants enabled, it also plants unrelated empty farmland based on neighboring crops, or plants nether wart on empty soul sand. It can fill deliberately empty plots and change mixed-crop layouts.

Timing controls use game ticks. Increase replant delay if the server has not processed a crop break before planting is attempted. These settings do not guarantee acceptance by server anti-cheat or protection systems.

## Build a supported Minecraft version

Use Java 25 and check out the version branch you want to build:

```bash
git switch 26.3     # or 26.2, 26.1, 1.21.11, 1.20.6, 1.19.4, 1.17.1
./gradlew build --warning-mode fail
```

`main` and `26.3` default to Minecraft 26.3. Each other version branch defaults to its own version and contains only that version's dependency profile and compatibility adapter. Switching a Gradle property does not replace switching branches.

The wrapper uses Gradle 9.9.1. Build with JDK 25; Gradle selects the target runtime JDK for tests and development launches, using the configured toolchain resolver if needed. Jars are written to `build/<version>/libs/`. Use the jar without `-sources` or `-dev` for playing. Minecraft 1.x targets produce remapped distribution jars.

## Older Minecraft versions

Support is for the exact patch versions listed above, not every patch in those series. Minecraft 1.20.6 is the highest 1.20 release; the selected 1.19 and 1.17 targets are 1.19.4 and 1.17.1. Other patches need their own verified port and are not claimed compatible.

| Minecraft | Java runtime | Fabric API | Cloth Config | ModMenu |
|---|---|---|---|---|
| 1.17.1 | 17 | 0.46.1+1.17 | 5.3.63 | 2.0.17 |
| 1.19.4 | 17 | 0.87.2+1.19.4 | 10.1.135 | 6.3.1 |
| 1.20.6 | 21 | 0.100.8+1.20.6 | 14.0.139 | 10.0.0 |

Legacy builds retain manual replanting, automatic presets, recovery, seed refill, and the config menu. Minecraft 1.17.1 uses Cloth Config 5: changing Manual tuning rebuilds the menu from unsaved values to reveal the detailed controls. Changes still apply only when saved.

## License

AutoCrop is licensed under the [GNU General Public License v3.0 (GPL-3.0-only)](LICENSE).
