package dev.enner.ultimatepvp.hud;

import net.minecraft.client.Minecraft;
import dev.enner.ultimatepvp.UltimatePvpClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

public final class GlassHud {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static boolean wasLeftDown;
    private static boolean wasRightDown;

    private GlassHud() {}

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("ultimatepvp", "glass_hud"),
                (graphics, deltaTracker) -> render(graphics)
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;
        var config = UltimatePvpClient.config();
        if (config == null || !config.getBoolean("hud.enabled", true)) return;

        long now = System.currentTimeMillis();
        long window = client.getWindow().handle();
        boolean leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS;
        boolean rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_2) == GLFW.GLFW_PRESS;

        if (leftDown && !wasLeftDown) LEFT_CLICKS.addLast(now);
        if (rightDown && !wasRightDown) RIGHT_CLICKS.addLast(now);
        wasLeftDown = leftDown;
        wasRightDown = rightDown;
        trim(LEFT_CLICKS, now);
        trim(RIGHT_CLICKS, now);

        // Layered translucent fills create a glass-like surface without shaders.
        int x = 8;
        int y = 8;
        int width = 196;
        int height = 76;

        graphics.fill(x + 2, y, x + width - 2, y + height, 0xB8121B2A);
        graphics.fill(x, y + 2, x + width, y + height - 2, 0xB8121B2A);
        graphics.fill(x + 3, y + 1, x + width - 3, y + 3, 0x55FFFFFF);
        graphics.fill(x + 1, y + 3, x + 2, y + height - 3, 0x44FFFFFF);
        graphics.fill(x + 3, y + height - 2, x + width - 3, y + height - 1, 0x3326C6F5);
        graphics.fill(x + 4, y + 5, x + width - 4, y + 6, 0x18FFFFFF);

        var font = client.font;
        graphics.text(font, "ULTIMATE  /  PVP", x + 10, y + 8, 0xFFEAF7FF, false);
        if (config.getBoolean("hud.fps.enabled", true)) {
            graphics.text(font, "FPS", x + 10, y + 25, 0xFF8FA9BD, false);
            graphics.text(font, Integer.toString(client.getFps()), x + 38, y + 25, 0xFFFFFFFF, false);
        }

        if (config.getBoolean("hud.cps.enabled", true)) {
            graphics.text(font, "CPS", x + 104, y + 25, 0xFF8FA9BD, false);
            graphics.text(font, LEFT_CLICKS.size() + " | " + RIGHT_CLICKS.size(), x + 132, y + 25, 0xFFFFFFFF, false);
        }

        if (config.getBoolean("hud.ping.enabled", true)) {
            graphics.text(font, "PING", x + 10, y + 43, 0xFF8FA9BD, false);
            graphics.text(font, ping(client), x + 42, y + 43, 0xFFFFFFFF, false);
        }

        if (config.getBoolean("hud.coordinates.enabled", true)) {
            graphics.text(font, "XYZ", x + 104, y + 43, 0xFF8FA9BD, false);
            graphics.text(font, coordinates(client.player), x + 132, y + 43, 0xFFFFFFFF, false);
        }
    }

    private static void trim(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) {
            clicks.removeFirst();
        }
    }

    private static String ping(Minecraft client) {
        if (client.getConnection() == null || client.player == null) return "--";
        PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
        return info == null ? "--" : info.getLatency() + "ms";
    }

    private static String coordinates(LocalPlayer player) {
        return (int) Math.floor(player.getX()) + " "
                + (int) Math.floor(player.getY()) + " "
                + (int) Math.floor(player.getZ());
    }
}
