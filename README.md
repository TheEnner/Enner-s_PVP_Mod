# Ultimate PvP Client

Client-side PvP HUD and utility mod for Minecraft 26.2 + Fabric.

## Foundation
- Fabric 26.2 / Loader / Fabric API project setup.
- Java 25 toolchain.
- Client-only entrypoint.
- Persistent properties configuration.
- Non-invasive detection of selected installed client mods.
- GitHub Actions build workflow.

## Compatibility policy
- No mixins in the initial foundation.
- No replacement of Minecraft's renderer or global HUD.
- No changing other mods' settings or keybindings.
- Optional integrations must be isolated and version-checked.
- Missing optional mods must never prevent startup.

## Planned features
FPS/CPS/ping HUD, keystrokes, coordinates, armor and potion timers, target HUD,
combo and hit feedback, configurable GUI, HUD editor and profiles.

## Build
Requires JDK 25 and Gradle 9.9.0 (used by CI). Run `gradle build`.
The JAR is generated in `build/libs/`.

This is the initial project foundation, not a claim that all planned features
are already implemented. Original Enner's PVP Mod source must be reviewed
before porting its code.
