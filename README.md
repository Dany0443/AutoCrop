# AutoCrop

A client-side Fabric mod that replants mature crops you break and optionally harvests nearby crops automatically.

This branch builds **AutoCrop 1.5.1 for Minecraft 26.4**. For the other supported Minecraft versions, use their matching version branches and downloads.

## Install and start farming

1. Use the AutoCrop 1.5.1 jar built for Minecraft 26.4.
2. Install Fabric Loader **0.20.1 or newer**, Fabric API, Cloth Config, and ModMenu for that same Minecraft version. Use **Java 25** for Minecraft 26.4.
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

Check out the `26.4` branch and use JDK 25.

```bash
git switch 26.4
./gradlew build --warning-mode fail
```

The playable jar is `build/26.4/libs/autocrop-1.5.1-mc26.4.jar`.

The build uses Fabric Loader 0.20.1, Fabric API 0.169.2+26.4, Cloth Config 26.3.161, and Mod Menu 22.0.0-beta.2. Use the Fabric edition of each dependency. AutoCrop uses Minecraft’s own settings widgets on 26.4 and keeps Cloth Config for reading and saving your settings.

## License

AutoCrop is licensed under the [GNU General Public License v3.0 (GPL-3.0-only)](LICENSE).
