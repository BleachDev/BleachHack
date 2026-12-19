# Porting to 26.3: parked features

Only part of BleachedHack is compiled right now: the core and the ClickGUI menu.
Everything else is **parked**: still in `src/main/java`, untouched, just left out of the build until it's ported.

## What decides what's built

| File | What it controls |
|---|---|
| `porting/ported.txt` | which `.java` files are compiled (paths relative to `src/main/java`) |
| `src/main/resources/bleachhack.modules.json` | which modules are loaded at start-up (by class name) |
| `src/main/resources/bleachhack.mixins.json` | which mixins are applied |
| `src/main/resources/bleachhack.commands.json` | the commands list (commands are parked entirely, see below) |

Full original lists, for copying names back: `porting/all-modules.json`, `porting/all-mixins.json`, `porting/all-commands.json`.

## Bringing a module back (example: Sprint)

1. Add `org/bleachhack/module/mods/Sprint.java` to `porting/ported.txt`.
2. Add `"Sprint"` to the `modules` list in `bleachhack.modules.json`.
3. `./gradlew compileJava`. The errors are now only Sprint's, plus anything it uses that isn't ported yet.
   If it needs another parked file (a util, an event, a mixin that fires its event), add that too.
4. Fix, build, commit.

A module that listens to an event only works if the mixin that *fires* that event is listed in `bleachhack.mixins.json`.
For example, `EventTick` is fired from `MixinMinecraftClient`, and in-game HUD drawing comes from `MixinInGameHud` (parked).

## Parked in code

Search for `PARKED(26.3)`. Lines commented out in `BleachHack.java`:
- the custom title screen (`gui/BleachTitleScreen.java` plus `gui/effect/`)
- chat commands (`command/`)
