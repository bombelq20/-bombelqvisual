package pl.bombelq.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class MenuScreen extends Screen {
    private static final String[] CATS = {"Kill efekty", "HUD", "Kosmetyki", "Trails", "Spotify", "Edycja"};
    private static final String[][][] ITEMS = {
            {{"kill_lightning", "Fioletowy piorun"}, {"kill_explosion", "Eksplozja"}, {"kill_souls", "Spirala dusz"},
                    {"kill_hearts", "Serca"}, {"kill_totem", "Totem"}},
            {{"coords", "Koordynaty"}, {"fps", "FPS"}, {"ping", "Ping"}, {"server", "Serwer"},
                    {"target", "Set i serca celu"}, {"keys", "Klawisze WASD"}, {"clock", "Zegar"}, {"kills", "Licznik killi"}},
            {{"cat_ears", "Kocie uszy"}, {"bunny_ears", "Królicze uszy"}, {"wings", "Skrzydła motyla"}, {"halo", "Aureola"}},
            {{"trail_purple", "Fioletowy"}, {"trail_pink", "Różowy"}, {"trail_flame", "Ogień"},
                    {"trail_stars", "Gwiazdki"}, {"trail_hearts", "Serduszka"}},
            {{"spotify", "Pokazuj muzykę"}},
    };
    private int cat;
    private boolean editing;
    private Hud.El drag;
    private int dx, dy;

    public MenuScreen() { super(Text.literal("bombelqvisuals")); }

    private int left() { return width / 2 - 180; }
    private int top() { return height / 2 - 105; }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x80000000);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        if (editing) {
            c.drawCenteredTextWithShadow(textRenderer, "Przeciągaj elementy myszką. ESC = wróć, prawy klik = reset", width / 2, 6, 0xFFFFFFFF);
            for (Hud.El e : Hud.ALL) {
                int[] p = Hud.place(e, width, height);
                c.fill(p[0] - 1, p[1] - 1, p[0] + e.w() + 1, p[1] + e.h() + 1, Config.is(e.id()) ? 0x80A020F0 : 0x80555555);
                Hud.draw(c, e, p[0], p[1], true);
            }
            return;
        }
        int x = left(), y = top();
        c.fill(x, y, x + 360, y + 210, 0xF0100818);
        c.fill(x, y, x + 360, y + 2, 0xFFA020F0);
        c.drawTextWithShadow(textRenderer, "bombelqvisuals", x + 8, y + 9, 0xFFC77DFF);
        for (int i = 0; i < CATS.length; i++) {
            int by = y + 28 + i * 22;
            if (i == cat) c.fill(x + 4, by, x + 90, by + 19, 0xFFA020F0);
            c.drawTextWithShadow(textRenderer, CATS[i], x + 10, by + 6, 0xFFFFFFFF);
        }
        String hover = null;
        for (int i = 0; i < ITEMS[cat].length; i++) {
            String id = ITEMS[cat][i][0];
            int by = y + 28 + i * 22;
            boolean over = inside(mx, my, x + 98, by, 130, 19);
            if (over) hover = id;
            c.fill(x + 98, by, x + 228, by + 19, over ? 0xFF3A2250 : 0xFF221430);
            c.drawTextWithShadow(textRenderer, ITEMS[cat][i][1], x + 103, by + 6, 0xFFFFFFFF);
            c.fill(x + 214, by + 5, x + 223, by + 14, Config.is(id) ? 0xFF1ED760 : 0xFF666666);
        }
        preview(c, x + 236, y + 28, mx, my, hover);
    }

    private void preview(DrawContext c, int x, int y, int mx, int my, String hover) {
        c.fill(x, y, x + 116, y + 172, 0xFF1B1026);
        c.drawTextWithShadow(textRenderer, "Podgląd", x + 5, y + 5, 0xFF999999);
        long t = System.currentTimeMillis();
        if (cat == 2) {
            InventoryScreen.drawEntity(c, x, y + 18, x + 116, y + 168, 55, 0.0625f, mx, my, client.player);
        } else if (cat == 0) {
            int px = x + 58;
            if (t % 1200 < 600) {
                for (int i = 0; i < 90; i++) {
                    int off = (int) (Math.sin(i / 7.0) * 10 * (1 - i / 90.0));
                    c.fill(px + off, y + 30 + i, px + off + 3, y + 31 + i, 0xFFA020F0);
                }
            }
            c.fill(px - 6, y + 120, px + 8, y + 134, 0xFFDDAA88);
            c.fill(px - 8, y + 134, px + 10, y + 158, 0xFF5544AA);
            button(c, x + 8, y + 150, "Testuj w grze");
        } else if (cat == 3) {
            int color = 0xA020F0;
            if (hover != null) color = switch (hover) {
                case "trail_pink" -> 0xFF66CC;
                case "trail_flame" -> 0xFF8800;
                case "trail_stars" -> 0xFFFFFF;
                case "trail_hearts" -> 0xFF3333;
                default -> 0xA020F0;
            };
            for (int i = 0; i < 14; i++) {
                int px = x + 100 - i * 7, py = y + 90 + (int) (Math.sin(t / 150.0 + i) * 8);
                c.fill(px, py, px + 4, py + 4, ((255 - i * 17) << 24) | color);
            }
        } else {
            String id = hover != null ? hover : (cat == 4 ? "spotify" : "target");
            for (Hud.El e : Hud.ALL) {
                if (!e.id().equals(id)) continue;
                c.getMatrices().push();
                float s = Math.min(1f, 110f / e.w());
                c.getMatrices().translate(x + (116 - e.w() * s) / 2, y + 60, 0);
                c.getMatrices().scale(s, s, 1);
                Hud.draw(c, e, 0, 0, true);
                c.getMatrices().pop();
            }
        }
    }

    private void button(DrawContext c, int x, int y, String label) {
        c.fill(x, y + 2, x + 100, y + 18, 0xFFA020F0);
        c.drawCenteredTextWithShadow(textRenderer, label, x + 50, y + 6, 0xFFFFFFFF);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (editing) {
            for (Hud.El e : Hud.ALL) {
                int[] p = Hud.place(e, width, height);
                if (!inside(mx, my, p[0], p[1], e.w(), e.h())) continue;
                if (btn == 1) {
                    Config.I.pos.remove(e.id());
                    Config.save();
                } else {
                    drag = e;
                    dx = (int) mx - p[0];
                    dy = (int) my - p[1];
                }
                return true;
            }
            return true;
        }
        int x = left(), y = top();
        for (int i = 0; i < CATS.length; i++) {
            if (inside(mx, my, x + 4, y + 28 + i * 22, 86, 19)) {
                if (i == 5) editing = true;
                else cat = i;
                return true;
            }
        }
        for (int i = 0; i < ITEMS[cat].length; i++) {
            if (inside(mx, my, x + 98, y + 28 + i * 22, 130, 19)) {
                Config.toggle(ITEMS[cat][i][0]);
                return true;
            }
        }
        if (cat == 0 && inside(mx, my, x + 244, y + 178, 100, 18)) {
            Vec3d look = client.player.getRotationVec(1f);
            Vec3d at = new Vec3d(client.player.getX() + look.x * 5, client.player.getY(), client.player.getZ() + look.z * 5);
            client.setScreen(null);
            Effects.play(client.world, at);
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double ddx, double ddy) {
        if (drag == null) return false;
        float fx = (float) (mx - dx) / Math.max(1, width - drag.w());
        float fy = (float) (my - dy) / Math.max(1, height - drag.h());
        Config.I.pos.put(drag.id(), new float[]{Math.max(0, Math.min(1, fx)), Math.max(0, Math.min(1, fy))});
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        drag = null;
        Config.save();
        return true;
    }

    @Override
    public void close() {
        if (editing) editing = false;
        else super.close();
    }

    @Override
    public boolean shouldPause() { return false; }
}
