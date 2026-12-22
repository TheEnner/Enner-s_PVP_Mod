package dev.enner.ultimatepvp.config;

import dev.enner.ultimatepvp.UltimatePvpClient;
import dev.enner.ultimatepvp.hud.GlassHud;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HudConfigScreen extends Screen {
    private final Screen parent;

    public HudConfigScreen(Screen parent) {
        super(Component.literal("Ultimate PvP Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = 230;
        int left = (this.width - buttonWidth) / 2;
        int top = Math.max(8, (this.height - 330) / 2);
        int row = 24;

        addToggle(left, top, "HUD", "hud.enabled");
        addToggle(left, top + row, "FPS", "hud.fps.enabled");
        addToggle(left, top + row * 2, "CPS", "hud.cps.enabled");
        addToggle(left, top + row * 3, "Ping", "hud.ping.enabled");
        addToggle(left, top + row * 4, "Coordinates", "hud.coordinates.enabled");
        addToggle(left, top + row * 5, "Target HUD", "hud.target.enabled");

        addCycle(left, top + row * 6, "Glass opacity", "hud.opacity", 35, 95, 10, "%");
        addCycle(left, top + row * 7, "Corner radius", "hud.radius", 0, 12, 2, " px");
        addCycle(left, top + row * 8, "Widget width", "hud.width", 80, 140, 10, "%");
        addCycle(left, top + row * 9, "Glass tint", "hud.tint", 0, 1, 1, "");
        addCycle(left, top + row * 10, "HUD theme", "hud.theme", 0, GlassHud.themeNames().length - 1, 1, "");

        addRenderableWidget(Button.builder(Component.literal("Edit HUD Layout"), button ->
                this.minecraft.gui.setScreen(new HudEditScreen(this))
        ).bounds(left, top + row * 11, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button ->
                this.minecraft.gui.setScreen(parent)
        ).bounds(left, top + row * 12, buttonWidth, 20).build());
    }

    private void addToggle(int x, int y, String label, String key) {
        boolean enabled = UltimatePvpClient.config().getBoolean(key, true);
        addRenderableWidget(Button.builder(toggleText(label, enabled), button -> {
            boolean next = !UltimatePvpClient.config().getBoolean(key, true);
            UltimatePvpClient.config().setBoolean(key, next);
            button.setMessage(toggleText(label, next));
        }).bounds(x, y, 230, 20).build());
    }

    private void addCycle(int x, int y, String label, String key, int min, int max, int step, String suffix) {
        int current = UltimatePvpClient.config().getInt(key, defaultValue(key));
        addRenderableWidget(Button.builder(cycleText(label, current, key, suffix), button -> {
            int next = UltimatePvpClient.config().getInt(key, defaultValue(key)) + step;
            if (next > max) next = min;
            UltimatePvpClient.config().setInt(key, next);
            button.setMessage(cycleText(label, next, key, suffix));
        }).bounds(x, y, 230, 20).build());
    }

    private static int defaultValue(String key) {
        return switch (key) {
            case "hud.opacity" -> 72;
            case "hud.radius" -> 10;
            case "hud.width" -> 100;
            case "hud.tint", "hud.theme" -> 0;
            default -> 0;
        };
    }

    private static Component cycleText(String label, int value, String key, String suffix) {
        String shown = key.equals("hud.tint")
                ? (value == 0 ? "Pure white" : "Warm milk")
                : key.equals("hud.theme") ? GlassHud.themeName(value) : value + suffix;
        return Component.literal(label + ": " + shown);
    }

    private static Component toggleText(String label, boolean enabled) {
        return Component.literal(label + ": " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
