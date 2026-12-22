package dev.enner.ultimatepvp.config;

import dev.enner.ultimatepvp.UltimatePvpClient;
import dev.enner.ultimatepvp.hud.GlassHud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudEditScreen extends Screen {
    private final Screen parent;
    private String dragging;
    private String selected = "fps";
    private double dragOffsetX;
    private double dragOffsetY;
    private Button smallerButton;
    private Button largerButton;
    private Button visibilityButton;
    private Button resetButton;

    public HudEditScreen(Screen parent) {
        super(Component.literal("HUD Layout Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = 78;
        int gap = 4;
        int total = buttonWidth * 5 + gap * 4;
        int left = (this.width - total) / 2;
        int y = this.height - 32;

        smallerButton = addRenderableWidget(Button.builder(Component.literal("Size -"), button -> changeScale(-10))
                .bounds(left, y, buttonWidth, 20).build());
        largerButton = addRenderableWidget(Button.builder(Component.literal("Size +"), button -> changeScale(10))
                .bounds(left + (buttonWidth + gap), y, buttonWidth, 20).build());
        visibilityButton = addRenderableWidget(Button.builder(Component.literal("Hide"), button -> toggleSelected())
                .bounds(left + (buttonWidth + gap) * 2, y, buttonWidth, 20).build());
        resetButton = addRenderableWidget(Button.builder(Component.literal("Reset"), button -> resetSelected())
                .bounds(left + (buttonWidth + gap) * 3, y, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(left + (buttonWidth + gap) * 4, y, buttonWidth, 20).build());
        updateControlLabels();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xB008101A);
        graphics.text(this.font, "HUD LAYOUT EDITOR", this.width / 2 - 54, 15, 0xFFFFFFFF, false);
        graphics.text(this.font, "Drag a widget to move it. Select one to edit its size or visibility.",
                Math.max(8, this.width / 2 - 174), 30, 0xFFE1E8EE, false);

        var config = UltimatePvpClient.config();
        for (String id : GlassHud.widgetIds()) {
            if (!config.getBoolean("hud." + id + ".enabled", true)) continue;
            int x = config.getInt("hud." + id + ".x", 8);
            int y = config.getInt("hud." + id + ".y", GlassHud.defaultY(id));
            GlassHud.drawWidget(graphics, id, GlassHud.previewValue(id), x, y, id.equals(selected));
        }
        int scale = config.getInt("hud." + selected + ".scale", 100);
        graphics.text(this.font, "Selected: " + selected.toUpperCase() + "  |  Scale: " + scale + "%",
                12, this.height - 48, 0xFFFFFFFF, false);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        if (event.button() == 0) {
            var config = UltimatePvpClient.config();
            for (String id : GlassHud.widgetIds()) {
                if (!config.getBoolean("hud." + id + ".enabled", true)) continue;
                int x = config.getInt("hud." + id + ".x", 8);
                int y = config.getInt("hud." + id + ".y", GlassHud.defaultY(id));
                if (event.x() >= x && event.x() <= x + GlassHud.widgetWidth(id)
                        && event.y() >= y && event.y() <= y + GlassHud.widgetHeight(id)) {
                    selected = id;
                    dragging = id;
                    dragOffsetX = event.x() - x;
                    dragOffsetY = event.y() - y;
                    updateControlLabels();
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (dragging != null && event.button() == 0) {
            int x = clamp((int) (event.x() - dragOffsetX), 0,
                    Math.max(0, this.width - GlassHud.widgetWidth(dragging)));
            int y = clamp((int) (event.y() - dragOffsetY), 0,
                    Math.max(0, this.height - GlassHud.widgetHeight(dragging)));
            var config = UltimatePvpClient.config();
            config.setIntTransient("hud." + dragging + ".x", x);
            config.setIntTransient("hud." + dragging + ".y", y);
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null && event.button() == 0) {
            dragging = null;
            UltimatePvpClient.config().save();
            return true;
        }
        return super.mouseReleased(event);
    }

    private void changeScale(int amount) {
        var config = UltimatePvpClient.config();
        int scale = clamp(config.getInt("hud." + selected + ".scale", 100) + amount, 80, 150);
        config.setInt("hud." + selected + ".scale", scale);
        updateControlLabels();
    }

    private void toggleSelected() {
        var config = UltimatePvpClient.config();
        boolean enabled = !config.getBoolean("hud." + selected + ".enabled", true);
        config.setBoolean("hud." + selected + ".enabled", enabled);
        updateControlLabels();
    }

    private void resetSelected() {
        var config = UltimatePvpClient.config();
        config.setInt("hud." + selected + ".x", 8);
        config.setInt("hud." + selected + ".y", GlassHud.defaultY(selected));
        config.setInt("hud." + selected + ".scale", 100);
        updateControlLabels();
    }

    private void updateControlLabels() {
        if (smallerButton == null) return;
        var config = UltimatePvpClient.config();
        int scale = config.getInt("hud." + selected + ".scale", 100);
        boolean enabled = config.getBoolean("hud." + selected + ".enabled", true);
        smallerButton.setMessage(Component.literal("Size -"));
        largerButton.setMessage(Component.literal("Size +"));
        visibilityButton.setMessage(Component.literal(enabled ? "Hide" : "Show"));
        resetButton.setMessage(Component.literal("Reset"));
        smallerButton.active = scale > 80;
        largerButton.active = scale < 150;
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
