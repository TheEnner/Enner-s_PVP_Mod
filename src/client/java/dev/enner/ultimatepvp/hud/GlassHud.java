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
            case "cps" -> cpsValue();
            case "ping" -> ping(client);
            case "coordinates" -> coordinates(client.player);
            case "target" -> target(client);
            default -> "";
        };
    }

    public static void drawWidget(GuiGraphicsExtractor graphics, String id, String value, int x, int y, boolean selected) {
        int width = widgetWidth(id);
        int height = widgetHeight();

        // Light Liquid Glass: translucent milky surface, soft shadow and crisp specular rim.
        // Keep the palette neutral-white; no blue/dark tint.
        int shadow = selected ? 0x26000000 : 0x18000000;
        int glass = selected ? 0xCFFFFFFF : 0xAFFFFFFF;
        int rim = selected ? 0xEFFFFFFF : 0xBFFFFFFF;
        int sheen = selected ? 0x70FFFFFF : 0x55FFFFFF;
        int lowerEdge = selected ? 0x55FFFFFF : 0x38FFFFFF;

        // Soft one-pixel drop shadow.
        graphics.fill(x + 2, y + 2, x + width - 2, y + height + 2, shadow);
        graphics.fill(x + 1, y + 3, x + width - 1, y + height + 1, shadow);

        // Rounded-looking glass silhouette, built from layered inset rectangles.
        graphics.fill(x + 3, y, x + width - 3, y + height, glass);
        graphics.fill(x + 1, y + 2, x + width - 1, y + height - 2, glass);
        graphics.fill(x + 2, y + 1, x + width - 2, y + height - 1, glass);

        // Bright top reflection and delicate perimeter highlights.
        graphics.fill(x + 5, y, x + width - 5, y + 1, rim);
        graphics.fill(x + 3, y + 1, x + width - 3, y + 2, sheen);
        graphics.fill(x + 1, y + 4, x + 2, y + height - 4, 0x66FFFFFF);
        graphics.fill(x + width - 2, y + 4, x + width - 1, y + height - 4, 0x44FFFFFF);
        graphics.fill(x + 5, y + height - 1, x + width - 5, y + height, lowerEdge);

        var font = Minecraft.getInstance().font;
        graphics.text(font, widgetLabel(id), x + 7, y + 8, 0xFF59616A, false);
        int valueX = x + 12 + font.width(widgetLabel(id));
        graphics.text(font, value, valueX, y + 8, 0xFF20252B, false);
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
