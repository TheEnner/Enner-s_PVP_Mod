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
    private static final String[] THEME_NAMES = {
            "Liquid Glass Light", "Liquid Glass Dark", "Frosted Milk", "Luxury Gold",
            "Platinum", "Pastel Dream", "Arctic Ice", "Emerald", "Amber", "Monochrome",
            "Holographic", "Cyber Neon", "Liquid Chrome", "Vanilla Cream", "Outline Vector"
    };
    // RGB values: surface, label, value, accent. Alpha is applied separately.
    private static final int[][] THEMES = {
            {0xFFFFFF, 0x59616A, 0x20252B, 0xFFFFFF},
            {0x20242B, 0xB7C0CC, 0xFFFFFF, 0x9CAFC5},
            {0xF5F5F0, 0x74746F, 0x292925, 0xFFFFFF},
            {0xFFF9EF, 0x8B7655, 0x40331F, 0xC6A15B},
            {0xE7EBEF, 0x65717D, 0x26313B, 0xB8C2CC},
            {0xF5EFFF, 0x88758F, 0x3D3048, 0xD5A9E8},
            {0xEAF8FF, 0x63899E, 0x19394A, 0x8EDBFA},
            {0xE9F7EF, 0x56816A, 0x1D4530, 0x65C58A},
            {0xFFF2DF, 0x9A7045, 0x4A2D13, 0xE8A34D},
            {0xF0F0F0, 0x666666, 0x171717, 0xA0A0A0},
            {0xEAFBFF, 0x527F91, 0x183A4A, 0x62DFF5},
            {0x21182F, 0xC5A8E8, 0xFFFFFF, 0xD66BFF},
            {0xE8E9EB, 0x62666D, 0x202328, 0xAEB5C0},
            {0xFFF8EA, 0x897B64, 0x403726, 0xD8C39C},
            {0xFFFFFF, 0x52606D, 0x17212B, 0x637D91}
    };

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

    public static List<String> widgetIds() { return WIDGETS; }

    public static String[] themeNames() { return THEME_NAMES.clone(); }

    public static String themeName(int index) {
        return THEME_NAMES[clamp(index, 0, THEME_NAMES.length - 1)];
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

    public static int widgetHeight() { return 24; }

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
        int radius = config == null ? 10 : clamp(config.getInt("hud.radius", 10), 0, 12);
        int opacity = config == null ? 72 : clamp(config.getInt("hud.opacity", 72), 20, 100);
        int themeIndex = config == null ? 0 : clamp(config.getInt("hud.theme", 0), 0, THEMES.length - 1);
        int[] theme = THEMES[themeIndex];
        int surface = theme[0];
        if (themeIndex == 0 && config != null && config.getInt("hud.tint", 0) == 1) surface = 0xF9F6EF;
        boolean outline = themeIndex == 14;
        int alpha = opacity * 255 / 100;
        int bodyAlpha = outline ? Math.max(8, alpha / 7) : alpha;
        int shadow = selected ? 0x30000000 : 0x18000000;
        int glass = (bodyAlpha << 24) | surface;
        int edge = ((Math.min(255, bodyAlpha + (outline ? 80 : 35))) << 24) | theme[3];
        int sheen = ((Math.min(255, bodyAlpha / 2 + 34)) << 24) | 0xFFFFFF;

        // Smooth-looking rounded silhouette, subtle rim, highlight and theme accent.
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
            if (row == 0 || row == height - 1) {
                graphics.fill(left, y + row, right, y + row + 1, edge);
            } else {
                graphics.fill(left, y + row, left + 1, y + row + 1, edge);
                graphics.fill(right - 1, y + row, right, y + row + 1, edge);
            }
            if (!outline && row <= 2) {
                graphics.fill(left + 2, y + row, right - 2, y + row + 1, row == 0 ? edge : sheen);
            }
        }
        int accentAlpha = outline ? 0xDD : 0xB0;
        int accent = (accentAlpha << 24) | theme[3];
        graphics.fill(x + 4, y + Math.max(5, height / 4), x + 6, y + height - Math.max(5, height / 4), accent);

        var font = Minecraft.getInstance().font;
        int textY = y + Math.max(2, (height - 9) / 2);
        int labelColor = 0xFF000000 | theme[1];
        int valueColor = 0xFF000000 | theme[2];
        graphics.text(font, widgetLabel(id), x + 10, textY, labelColor, false);
        int valueX = x + 15 + font.width(widgetLabel(id));
        graphics.text(font, value, valueX, textY, valueColor, false);
    }

    private static String cpsValue() {
        long now = System.currentTimeMillis();
        trim(LEFT_CLICKS, now);
        trim(RIGHT_CLICKS, now);
        return LEFT_CLICKS.size() + " | " + RIGHT_CLICKS.size();
    }

    private static void trim(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) clicks.removeFirst();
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
        if (entity instanceof LivingEntity living) return name + " " + Math.round(living.getHealth()) + " HP";
        return name;
    }

    private static String coordinates(LocalPlayer player) {
        return (int) Math.floor(player.getX()) + " "
                + (int) Math.floor(player.getY()) + " "
                + (int) Math.floor(player.getZ());
    }
}
