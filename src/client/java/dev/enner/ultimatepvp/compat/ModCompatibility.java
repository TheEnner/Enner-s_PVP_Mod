package dev.enner.ultimatepvp.compat;

import dev.enner.ultimatepvp.UltimatePvpClient;
import net.fabricmc.loader.api.FabricLoader;

import java.util.Set;

public final class ModCompatibility {
    private static final Set<String> KNOWN_MODS = Set.of(
            "sodium", "iris", "modmenu", "immediatelyfast", "entityculling",
            "lithium", "ferritecore", "dynamic_fps", "appleskin",
            "xaerominimap", "xaeroworldmap", "emi", "roughlyenoughitems",
            "jade", "betterf3", "litematica", "minihud", "zoomify"
    );

    private ModCompatibility() {}

    public static void logDetectedMods() {
        FabricLoader.getInstance().getAllMods().stream()
                .map(mod -> mod.getMetadata().getId())
                .filter(KNOWN_MODS::contains)
                .sorted()
                .forEach(id -> UltimatePvpClient.LOGGER.info("Detected optional mod: {}", id));
    }
}
