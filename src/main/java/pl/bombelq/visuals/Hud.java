package pl.bombelq.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Hud {
    /** id, nazwa, szerokosc, wysokosc, domyslne x i y (ulamek ekranu) */
    public record El(String id, String name, int w, int h, float x, float y) { }

    public static final El[] ALL = {
            new El("coords", "Koordynaty", 130, 16, 0f, 0.02f),
            new El("fps", "FPS", 56, 16, 0f, 0.1f),
            new El("ping", "Ping", 64, 16, 0f, 0.18f),
            new El("server", "Serwer", 130, 16, 0f, 0.26f),
            new El("clock", "Zegar", 50, 16, 1f, 0.02f),
            new El("kills", "Licznik zabójstw", 60, 16, 1f, 0.1f),
            new El("keys", "Klawisze WASD", 56, 37, 0f, 0.6f),
            new El("target", "Set i serca celu", 130, 44, 0.5f, 0.76f),
            new El("spotify", "Spotify", 160, 26, 1f, 0.3f),
    };

    public static int[] place(El e, int sw, int sh) {
        float[] p = Config.I.pos.getOrDefault(e.id(), new float[]{e.x(), e.y()});
        return new int[]{Math.round(p[0] * Math.max(0, sw - e.w())), Math.round(p[1] * Math.max(0, sh - e.h()))};
    }

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.currentScreen instanceof MenuScreen) return;
        for (El e : ALL) {
            if (!Config.is(e.id())) continue;
            int[] p = place(e, c.getScaledWindowWidth(), c.getScaledWindowHeight());
            draw(c, e, p[0], p[1], false);
        }
    }

    public static void draw(DrawContext c, El e, int x, int y, boolean preview) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var me = mc.player;
        switch (e.id()) {
            case "coords" -> box(c, e, x, y, String.format("XYZ %d %d %d", me.getBlockX(), me.getBlockY(), me.getBlockZ()));
            case "fps" -> box(c, e, x, y, "FPS " + mc.getCurrentFps());
            case "ping" -> {
                var entry = mc.getNetworkHandler().getPlayerListEntry(me.getUuid());
                box(c, e, x, y, "Ping " + (entry == null ? 0 : entry.getLatency()) + "ms");
            }
            case "server" -> {
                var s = mc.getCurrentServerEntry();
                box(c, e, x, y, s == null ? "Singleplayer" : s.address);
            }
            case "clock" -> box(c, e, x, y, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
            case "kills" -> box(c, e, x, y, "Kille " + Effects.kills);
            case "keys" -> {
                key(c, "W", x + 19, y, mc.options.forwardKey.isPressed());
                key(c, "A", x, y + 19, mc.options.leftKey.isPressed());
                key(c, "S", x + 19, y + 19, mc.options.backKey.isPressed());
                key(c, "D", x + 38, y + 19, mc.options.rightKey.isPressed());
            }
            case "spotify" -> {
                String t = Spotify.track;
                if (t.isEmpty() && !preview) return;
                panel(c, x, y, e.w(), e.h());
                c.drawTextWithShadow(mc.textRenderer, "♫ Spotify", x + 5, y + 4, 0xFF1ED760);
                c.drawTextWithShadow(mc.textRenderer,
                        mc.textRenderer.trimToWidth(t.isEmpty() ? "Nic nie gra" : t, e.w() - 10), x + 5, y + 15, 0xFFFFFFFF);
            }
            case "target" -> {
                PlayerEntity t = preview ? me : looked();
                if (t == null) return;
                panel(c, x, y, e.w(), e.h());
                c.drawTextWithShadow(mc.textRenderer, t.getName().getString(), x + 5, y + 4, 0xFFFFFFFF);
                String hp = String.format("%.1f ❤", t.getHealth() / 2);
                if (t.getAbsorptionAmount() > 0) hp += String.format(" +%.1f", t.getAbsorptionAmount() / 2);
                c.drawTextWithShadow(mc.textRenderer, hp, x + e.w() - 5 - mc.textRenderer.getWidth(hp), y + 4, 0xFFFF5555);
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                        EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
                for (int i = 0; i < slots.length; i++) {
                    ItemStack s = t.getEquippedStack(slots[i]);
                    c.drawItem(s, x + 5 + i * 20, y + 18);
                    c.drawStackOverlay(mc.textRenderer, s, x + 5 + i * 20, y + 18);
                }
                float f = Math.min(1f, t.getHealth() / t.getMaxHealth());
                c.fill(x + 4, y + 38, x + 4 + (int) ((e.w() - 8) * f), y + 41, 0xFFA020F0);
            }
            default -> { }
        }
    }

    private static PlayerEntity looked() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Vec3d eye = mc.player.getEyePos();
        Vec3d end = mc.player.raycast(32, 1f, false).getPos(); // sciany zaslaniaja
        PlayerEntity best = null;
        double dist = Double.MAX_VALUE;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || p.isInvisible()) continue;
            var hit = p.getBoundingBox().expand(0.1).raycast(eye, end);
            if (hit.isPresent() && eye.squaredDistanceTo(hit.get()) < dist) {
                dist = eye.squaredDistanceTo(hit.get());
                best = p;
            }
        }
        return best;
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, 0xC0140A1E);
        c.fill(x, y, x + 2, y + h, 0xFFA020F0);
    }

    private static void box(DrawContext c, El e, int x, int y, String text) {
        panel(c, x, y, e.w(), e.h());
        var tr = MinecraftClient.getInstance().textRenderer;
        c.drawTextWithShadow(tr, tr.trimToWidth(text, e.w() - 8), x + 6, y + 4, 0xFFFFFFFF);
    }

    private static void key(DrawContext c, String k, int x, int y, boolean down) {
        c.fill(x, y, x + 18, y + 18, down ? 0xE0A020F0 : 0xC0140A1E);
        c.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, k, x + 6, y + 5, 0xFFFFFFFF);
    }
}
