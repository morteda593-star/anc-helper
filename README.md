# Anchor Macro (Fabric 1.21.11)

Client-side Fabric mod for Minecraft Java 1.21.11 that performs a one-key macro:

1. Place a Respawn Anchor from your hotbar on the block you're looking at.
2. Switch to Glowstone in your hotbar.
3. Right-click the placed anchor once to charge it.
4. Switch back to the Respawn Anchor slot.

It **does not** right-click the anchor again (so it won't explode).

## Features
- Toggle ON/OFF in the config screen.
- Configurable trigger key (keyboard key). Press the button, then press a key (Esc cancels).
- Config saved to `config/anchormacro.json`.
- Safe reset if you die, change world, or open a screen mid-sequence.
- Actionbar messages if the macro can't run (missing items / not looking at a block).

## Usage
1. Install Fabric Loader + Fabric API for Minecraft 1.21.11.
2. Put the mod jar in your `mods` folder.
3. Open **Options -> Anchor Macro** to set the trigger key and enable/disable.
4. In-game (no screen open), look at a block and press the trigger key.

## Build
Requires Java 21.

```bash
./gradlew build
```

The jar will be in `build/libs/`.
