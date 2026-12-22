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
    private double dragOffsetX;
    private double dragOffsetY;

    public HudEditScreen(Screen parent) {
        super(Component.literal("Move HUD Widgets"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = 100;
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds((this.width - buttonWidth) / 2, this.height - 34, buttonWidth, 20).build());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xB008101A);
        graphics.text(this.font, "DRAG EACH WIDGET TO MOVE IT", this.width / 2 - 91, 18, 0xFFFFFFFF, false);
        graphics.text(this.font, "Drag widgets with left mouse | Esc to exit", this.width / 2 - 83, 32, 0xFF9DB8CC, false);
        var config = UltimatePvpClient.config();
        for (String id : GlassHud.widgetIds()) {
            if (!config.getBoolean("hud." + id + ".enabled", true)) continue;
            int x = config.getInt("hud." + id + ".x", 8);
            int y = config.getInt("hud." + id + ".y", GlassHud.defaultY(id));
            GlassHud.drawWidget(graphics, id, GlassHud.previewValue(id), x, y, id.equals(dragging));
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            var config = UltimatePvpClient.config();
            for (String id : GlassHud.widgetIds()) {
                if (!config.getBoolean("hud." + id + ".enabled", true)) continue;
                int x = config.getInt("hud." + id + ".x", 8);
                int y = config.getInt("hud." + id + ".y", GlassHud.defaultY(id));
                if (event.x() >= x && event.x() <= x + GlassHud.widgetWidth(id)
                        && event.y() >= y && event.y() <= y + GlassHud.widgetHeight()) {
                    dragging = id;
                    dragOffsetX = event.x() - x;
                    dragOffsetY = event.y() - y;
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (dragging != null && event.button() == 0) {
            int x = clamp((int) (event.x() - dragOffsetX), 0, Math.max(0, this.width - GlassHud.widgetWidth(dragging)));
            int y = clamp((int) (event.y() - dragOffsetY), 0, Math.max(0, this.height - GlassHud.widgetHeight()));
            var config = UltimatePvpClient.config();
            config.setInt("hud." + dragging + ".x", x);
            config.setInt("hud." + dragging + ".y", y);
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null && event.button() == 0) {
            dragging = null;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
