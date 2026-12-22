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

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public final class GlassHud {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static final List<String> WIDGETS = List.of("fps", "cps", "ping", "coordinates", "target");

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

        for (String id : WIDGETS) {
            if (!config.getBoolean("hud." + id + ".enabled", true)) continue;
            int x = config.getInt("hud." + id + ".x", 8);
            int y = config.getInt("hud." + id + ".y", defaultY(id));
            drawWidget(graphics, id, value(client, id), x, y, false);
        }
    }

    public static void recordMouseClick(int button) {
        ClientConfig config = UltimatePvpClient.config();
        if (config == null || !config.getBoolean("hud.cps.enabled", true)) return;
        long now = System.currentTimeMillis();
        if (button == 0) LEFT_CLICKS.addLast(now);
        else if (button == 1) RIGHT_CLICKS.addLast(now);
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
        int base = switch (id) {
            case "fps" -> 86;
            case "cps" -> 104;
            case "ping" -> 96;
            case "coordinates" -> 142;
            case "target" -> 180;
            default -> 100;
        };
        ClientConfig config = UltimatePvpClient.config();
        int scale = config == null ? 100 : clamp(config.getInt("hud.width", 100), 80, 140);
        int individualScale = config == null ? 100
                : clamp(config.getInt("hud." + id + ".scale", 100), 80, 150);
        return base * scale * individualScale / 10000;
    }

    public static int widgetHeight() {
        return 24;
    }

    public static int widgetHeight(String id) {
        ClientConfig config = UltimatePvpClient.config();
        int scale = config == null ? 100
                : clamp(config.getInt("hud." + id + ".scale", 100), 80, 150);
        return Math.max(19, 24 * scale / 100);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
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
            case "cps" -> cpsValue();
            case "ping" -> ping(client);
            case "coordinates" -> coordinates(client.player);
            case "target" -> target(client);
            default -> "";
        };
    }

    public static void drawWidget(GuiGraphicsExtractor graphics, String id, String value, int x, int y, boolean selected) {
        ClientConfig config = UltimatePvpClient.config();
        int width = widgetWidth(id);
        int height = widgetHeight(id);
        int radius = config == null ? 7 : clamp(config.getInt("hud.radius", 7), 0, 12);
        int opacity = config == null ? 68 : clamp(config.getInt("hud.opacity", 68), 35, 95);
        boolean warmTint = config != null && config.getInt("hud.tint", 0) == 1;
        int base = warmTint ? 0xFFF9F6EF : 0xFFFFFFFF;
        int alpha = opacity * 255 / 100;

        // Light Liquid Glass palette, with user-adjustable opacity and tint.
        int shadow = selected ? 0x26000000 : 0x18000000;
        int glass = (alpha << 24) | (base & 0x00FFFFFF);
        int rim = ((Math.min(255, alpha + 24)) << 24) | (base & 0x00FFFFFF);
        int sheen = ((Math.min(255, alpha / 2 + 32)) << 24) | (base & 0x00FFFFFF);
        int lowerEdge = ((Math.min(255, alpha / 3 + 24)) << 24) | (base & 0x00FFFFFF);

        // Rounded shadow and glass body, drawn as horizontal spans for clean pixel-rounded corners.
        for (int row = 0; row < height; row++) {
            int safeRadius = Math.min(radius, Math.min(width / 2, height / 2));
            int inset = safeRadius > 0 && row < safeRadius
                    ? safeRadius - (int) Math.floor(Math.sqrt(safeRadius * safeRadius - (safeRadius - row) * (safeRadius - row)))
                    : safeRadius > 0 && row >= height - safeRadius
                    ? safeRadius - (int) Math.floor(Math.sqrt(safeRadius * safeRadius - (row - (height - safeRadius - 1)) * (row - (height - safeRadius - 1))))
                    : 0;
            int left = x + inset;
            int right = x + width - inset;
            graphics.fill(left + 1, y + row + 2, right - 1, y + row + 3, shadow);
            graphics.fill(left, y + row, right, y + row + 1, glass);
            if (row <= 2) {
                graphics.fill(left + 2, y + row, right - 2, y + row + 1, row == 0 ? rim : sheen);
            }
            if (row == height - 1) {
                graphics.fill(left + 3, y + row, right - 3, y + row + 1, lowerEdge);
            }
            if (inset <= 1 && row > 3 && row < height - 4) {
                graphics.fill(left, y + row, left + 1, y + row + 1, 0x66FFFFFF);
                graphics.fill(right - 1, y + row, right, y + row + 1, 0x44FFFFFF);
            }
        }

        var font = Minecraft.getInstance().font;
        int textY = y + Math.max(2, (height - 9) / 2);
        graphics.text(font, widgetLabel(id), x + 7, textY, 0xFF59616A, false);
        int valueX = x + 12 + font.width(widgetLabel(id));
        graphics.text(font, value, valueX, textY, 0xFF20252B, false);
    }

    private static String cpsValue() {
        long now = System.currentTimeMillis();
        trim(LEFT_CLICKS, now);
        trim(RIGHT_CLICKS, now);
        return LEFT_CLICKS.size() + " | " + RIGHT_CLICKS.size();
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
