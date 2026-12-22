# Performance profile: Windows 11 / 6 GB RAM / Intel UHD + NVIDIA MX330

This profile targets Minecraft Java 26.2 at 1366x768. A stable 144 FPS is a goal, not a guarantee; the MX330 and i5-1035G1 may become the limit in busy scenes.

## Recommended starting settings

- Use the NVIDIA MX330 for `javaw.exe` in Windows Graphics settings / NVIDIA Control Panel.
- Render distance: 6-8 chunks.
- Simulation distance: 4-5 chunks.
- Graphics: Fast.
- Smooth lighting: Off or Minimum.
- Clouds: Off.
- Particles: Decreased or Minimal.
- Entity distance: 50-75%.
- Entity shadows: Off.
- VSync: Off when using an FPS cap; set the cap to the monitor refresh rate or a little below it.
- Resolution: keep 1366x768; avoid supersampling.
- Disable shaders for the Extreme FPS profile. Iris shaders can be enabled in a visual-quality profile, but will reduce FPS.
- Close browsers, launchers, recording software, and other memory-heavy apps before starting the game.

## Java memory

With only 6 GB of system RAM, do not allocate most of the machine's memory to Minecraft. Start with a 2.5-3 GB maximum heap if the launcher permits it, and avoid running other large applications. Increase only if logs show memory pressure; a larger heap does not automatically improve FPS.

## Compatibility

Use only versions explicitly marked compatible with Minecraft 26.2. Sodium can help rendering performance; Lithium targets game logic; FerriteCore can reduce memory use. Add one mod at a time and test startup before adding the next. Do not install duplicate or incompatible optimization mods.

## Implementation status

This document is a conservative starting profile, not an automatic system optimizer. The mod currently does not rewrite Minecraft's global video settings, Windows power plan, GPU driver settings, or Java launcher arguments. Those changes require explicit user control and in-game/hardware testing.

The first code-side optimization avoids polling mouse buttons for CPS when the CPS widget is disabled. Further whole-client optimizations must be measured and tested against the exact 26.2 APIs before being enabled by default.
