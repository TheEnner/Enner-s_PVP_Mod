package dev.enner.ultimatepvp;

import dev.enner.ultimatepvp.compat.ModCompatibility;
import dev.enner.ultimatepvp.config.ClientConfig;
import dev.enner.ultimatepvp.hud.GlassHud;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class UltimatePvpClient implements ClientModInitializer {
    public static final String MOD_ID = "ultimatepvp";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static ClientConfig config;

    @Override
    public void onInitializeClient() {
        config = ClientConfig.load();
        ModCompatibility.logDetectedMods();
        GlassHud.register();
        LOGGER.info("Ultimate PvP Client initialized.");
    }

    public static ClientConfig config() {
        return config;
    }
}
