package dev.enner.ultimatepvp.config;

import dev.enner.ultimatepvp.UltimatePvpClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ClientConfig {
    private final Properties values = new Properties();
    private final Path file;

    private ClientConfig(Path file) {
        this.file = file;
    }

    public static ClientConfig load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("ultimatepvp.properties");
        ClientConfig config = new ClientConfig(path);
        if (Files.isRegularFile(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                config.values.load(reader);
            } catch (IOException e) {
                UltimatePvpClient.LOGGER.error("Unable to read config", e);
            }
        }
        config.values.putIfAbsent("hud.enabled", "true");
        config.values.putIfAbsent("hud.fps.enabled", "true");
        config.values.putIfAbsent("hud.cps.enabled", "true");
        config.values.putIfAbsent("hud.ping.enabled", "true");
        config.values.putIfAbsent("hud.coordinates.enabled", "true");
        config.values.putIfAbsent("hud.target.enabled", "true");
        config.values.putIfAbsent("hud.fps.x", "8");
        config.values.putIfAbsent("hud.fps.y", "8");
        config.values.putIfAbsent("hud.cps.x", "8");
        config.values.putIfAbsent("hud.cps.y", "42");
        config.values.putIfAbsent("hud.ping.x", "8");
        config.values.putIfAbsent("hud.ping.y", "76");
        config.values.putIfAbsent("hud.coordinates.x", "8");
        config.values.putIfAbsent("hud.coordinates.y", "110");
        config.values.putIfAbsent("hud.target.x", "8");
        config.values.putIfAbsent("hud.target.y", "144");
        config.save();
        return config;
    }

    public boolean getBoolean(String key, boolean fallback) {
        return Boolean.parseBoolean(values.getProperty(key, Boolean.toString(fallback)));
    }

    public int getInt(String key, int fallback) {
        try {
            return Integer.parseInt(values.getProperty(key, Integer.toString(fallback)));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public String getString(String key, String fallback) {
        return values.getProperty(key, fallback);
    }

    public void setBoolean(String key, boolean value) {
        values.setProperty(key, Boolean.toString(value));
        save();
    }

    public void setInt(String key, int value) {
        values.setProperty(key, Integer.toString(value));
        save();
    }

    public void setIntTransient(String key, int value) {
        values.setProperty(key, Integer.toString(value));
    }

    public void setString(String key, String value) {
        values.setProperty(key, value);
        save();
    }

    public void save() {
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                values.store(writer, "Ultimate PvP Client settings");
            }
        } catch (IOException e) {
            UltimatePvpClient.LOGGER.error("Unable to save config", e);
        }
    }
}
