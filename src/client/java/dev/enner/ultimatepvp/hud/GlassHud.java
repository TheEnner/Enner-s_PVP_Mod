package dev.enner.ultimatepvp.hud;

import dev.enner.ultimatepvp.UltimatePvpClient;
import dev.enner.ultimatepvp.config.ClientConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public final class GlassHud {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static final List<String> WIDGETS = List.of("fps", "cps", "ping", "coordinates", "target");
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
        ClientConfig config = UltimatePvpClient.config();
        if (config == null || !config.getBoolean("hud.enabled", true)) return;

        boolean showCps = config.getBoolean("hud.cps.enabled", true);
        if (showCps) {
            updateClicks(System.currentTimeMillis());
        }
        for (String id : WIDGETS) {
            if (!config.getBoolean("hud." + id + ".enabled", true)) continue;
            int x = config.getInt("hud." + id + ".x", 8);
            int y = config.getInt("hud." + id + ".y", defaultY(id));
            drawWidget(graphics, id, value(client, id), x, y, false);
        }
    }

    private static void updateClicks(long now) {
        Minecraft client = Minecraft.getInstance();
        long window = client.getWindow().handle();
        boolean leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS;
        boolean rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_2) == GLFW.GLFW_PRESS;
        if (leftDown && !wasLeftDown) LEFT_CLICKS.addLast(now);
        if (rightDown && !wasRightDown) RIGHT_CLICKS.addLast(now);
        wasLeftDown = leftDown;
        wasRightDown = rightDown;
        trim(LEFT_CLICKS, now);
        trim(RIGHT_CLICKS, now);
    }

    public static List<String> widgetIds() {
        return WIDGETS;
    }

    public static int defaultY(String id) {
        return switch (id) {
            case "fps" -> 8;
            case "cps" -> 42;
            case "ping" -> 76;
            case "coordinates" -> 110;
            case "target" -> 144;
            default -> 8;
        };
    }

    public static int widgetWidth(String id) {
        return switch (id) {
            case "fps" -> 86;
            case "cps" -> 104;
            case "ping" -> 96;
            case "coordinates" -> 142;
            case "target" -> 180;
            default -> 100;
        };
    }

    public static int widgetHeight() {
        return 24;
    }

    public static String widgetLabel(String id) {
        return switch (id) {
            case "fps" -> "FPS";
            case "cps" -> "CLICKS";
            case "ping" -> "PING";
            case "coordinates" -> "XYZ";
            case "target" -> "TARGET";
            default -> id.toUpperCase();
        };
    }

    public static String previewValue(String id) {
        return switch (id) {
            case "fps" -> "144";
            case "cps" -> "8 | 2";
            case "ping" -> "32ms";
            case "coordinates" -> "120 64 -240";
            case "target" -> "Player 20 HP";
            default -> "";
        };
    }

    private static String value(Minecraft client, String id) {
        return switch (id) {
            case "fps" -> Integer.toString(client.getFps());
            case "cps" -> LEFT_CLICKS.size() + " | " + RIGHT_CLICKS.size();
            case "ping" -> ping(client);
            case "coordinates" -> coordinates(client.player);
            case "target" -> target(client);
            default -> "";
        };
    }

    public static void drawWidget(GuiGraphicsExtractor graphics, String id, String value, int x, int y, boolean selected) {
        int width = widgetWidth(id);
        int height = widgetHeight();
        int background = selected ? 0xE02B6688 : 0xB8121B2A;
        graphics.fill(x + 2, y, x + width - 2, y + height, background);
        graphics.fill(x, y + 2, x + width, y + height - 2, background);
        graphics.fill(x + 4, y + 1, x + width - 4, y + 2, 0x66FFFFFF);
        graphics.fill(x + 1, y + 4, x + 2, y + height - 4, 0x44FFFFFF);
        graphics.fill(x + 4, y + height - 2, x + width - 4, y + height - 1, 0x4426C6F5);
        var font = Minecraft.getInstance().font;
        graphics.text(font, widgetLabel(id), x + 7, y + 8, 0xFF9DB8CC, false);
        int valueX = x + 12 + font.width(widgetLabel(id));
        graphics.text(font, value, valueX, y + 8, 0xFFFFFFFF, false);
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

    private static String target(Minecraft client) {
        Entity entity = client.crosshairPickEntity;
        if (entity == null || !entity.isAlive()) return "None";
        String name = entity.getName().getString();
        if (entity instanceof LivingEntity living) {
            return name + " " + Math.round(living.getHealth()) + " HP";
        }
        return name;
    }

    private static String coordinates(LocalPlayer player) {
        return (int) Math.floor(player.getX()) + " "
                + (int) Math.floor(player.getY()) + " "
                + (int) Math.floor(player.getZ());
    }
}
