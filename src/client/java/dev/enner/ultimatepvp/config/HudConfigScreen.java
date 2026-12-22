package dev.enner.ultimatepvp.config;

import dev.enner.ultimatepvp.UltimatePvpClient;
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
        int buttonWidth = 220;
        int left = (this.width - buttonWidth) / 2;
        int top = this.height / 4;

        addToggle(left, top, "HUD", "hud.enabled");
        addToggle(left, top + 26, "FPS", "hud.fps.enabled");
        addToggle(left, top + 52, "CPS", "hud.cps.enabled");
        addToggle(left, top + 78, "Ping", "hud.ping.enabled");
        addToggle(left, top + 104, "Coordinates", "hud.coordinates.enabled");
        addToggle(left, top + 130, "Target HUD", "hud.target.enabled");

        addRenderableWidget(Button.builder(Component.literal("Edit HUD Layout"), button ->
                this.minecraft.gui.setScreen(new HudEditScreen(this))
        ).bounds(left, top + 166, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button ->
                this.minecraft.gui.setScreen(parent)
        ).bounds(left, top + 166, buttonWidth, 20).build());
    }

    private void addToggle(int x, int y, String label, String key) {
        boolean enabled = UltimatePvpClient.config().getBoolean(key, true);
        addRenderableWidget(Button.builder(toggleText(label, enabled), button -> {
            boolean next = !UltimatePvpClient.config().getBoolean(key, true);
            UltimatePvpClient.config().setBoolean(key, next);
            button.setMessage(toggleText(label, next));
        }).bounds(x, y, 220, 20).build());
    }

    private static Component toggleText(String label, boolean enabled) {
        return Component.literal(label + ": " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
