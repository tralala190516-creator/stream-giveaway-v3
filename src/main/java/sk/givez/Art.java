package sk.givez;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Animacie styroch hier. */
public final class Art {
    private Art() { }

    private static void card(GuiGraphicsExtractor g, Font font, String name, String state, int x, int y, int color) {
        int w = 10 + font.width(name) + (state.isEmpty() ? 0 : font.width(state) + 8);
        g.fill(x - w / 2, y, x + w / 2, y + 16, color);
        g.fill(x - w / 2 + 2, y + 2, x - w / 2 + 14, y + 14, Skins.color(name));
        g.text(font, name, x - w / 2 + 18, y + 4, 0xFFFFFFFF);
        if (!state.isEmpty()) g.text(font, state, x - w / 2 + 24 + font.width(name), y + 4, 0xFFFFDDDD);
    }

    public static void render(GuiGraphicsExtractor g, Font font, int width, int height) {
        List<String> names = new ArrayList<>(Zone.playerNames());
        int cx = width / 2, cy = height / 2;
        g.centeredText(font, Zone.game().toUpperCase(), cx, 14, 0xFFFFD700);
        if (names.isEmpty()) {
            g.centeredText(font, "Entries open - type " + Zone.joinCommand + " in chat", cx, cy, 0xFFAAAAAA);
            return;
        }
        long seed = Zone.seed() * 17L;
        int win = Zone.pick(names.size(), seed);
        float t = Zone.progress();
        switch (Zone.game()) {
            case "Escape the Police" -> police(g, font, width, height, cx, cy, names, win, t);
            case "Spin the Wheel" -> wheel(g, font, width, height, cx, cy, names, win, t);
            case "Horse Racing" -> race(g, font, width, height, names, win, t, true);
            default -> race(g, font, width, height, names, win, t, false);
        }
    }

    /** Policia sa zvieraju okolo hracov, kto ostane, vyhra. */
    private static void police(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                               List<String> names, int winner, float t) {
        for (int i = 0; i < names.size(); i++) {
            double a = 2 * Math.PI * i / Math.max(1, names.size());
            double radius = Math.min(cx, cy) * (0.85 - t * 0.45);
            int x = cx + (int) (Math.cos(a) * radius);
            int y = cy + (int) (Math.sin(a) * radius * 0.8);
            boolean caught = i != winner && t > 0.35 + i * 0.05;
            card(g, font, names.get(i), caught ? "CAUGHT" : "RUNNING", x, y, caught ? 0xAAFF3333 : 0xAA33AA33);
        }
        for (int i = 0; i < 10; i++) {
            double a = 2 * Math.PI * i / 10;
            double radius = Math.min(cx, cy) * (1.05 - t * 0.6);
            card(g, font, "Police", "", cx + (int) (Math.cos(a) * radius),
                    cy + (int) (Math.sin(a) * radius * 0.8), 0xAA3355FF);
        }
        g.centeredText(font, "Closing in: " + (int) (t * 100) + "%", cx, height - 40, 0xFFFFFFFF);
    }

    /** Koleso sa toci a zastavi na vyhercovi. */
    private static void wheel(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                              List<String> names, int winner, float t) {
        int n = Math.max(1, names.size());
        int active = (int) Math.floor((1 - Math.pow(1 - t, 3)) * (n * 6 + winner)) % n;
        int r = Math.max(50, Math.min(140, cy - 80));
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n - Math.PI / 2;
            int x = cx + (int) (Math.cos(a) * r * 1.9);
            int y = cy + (int) (Math.sin(a) * r * 0.9);
            int w = Math.max(38, font.width(names.get(i)) / 2 + 12);
            g.fill(x - w, y - 6, x + w, y + 15, i == active ? 0xFFE0A000 : 0xAA333355);
            g.fill(x - w + 3, y - 3, x - w + 15, y + 12, Skins.color(names.get(i)));
            g.text(font, names.get(i), x - w + 19, y + 2, 0xFFFFFFFF);
        }
        g.centeredText(font, names.get(active), cx, cy, 0xFFFFFF55);
    }

    /** Preteky: kone alebo clny v drahach. */
    private static void race(GuiGraphicsExtractor g, Font font, int width, int height, List<String> names,
                             int winner, float t, boolean horse) {
        int left = 30, right = width - 44, top = 44;
        int lane = Math.max(18, Math.min(24, (height - top - 50) / Math.max(1, names.size())));
        g.fill(right - 4, top - 6, right, top + names.size() * lane, 0x66FFFFFF);
        for (int i = 0; i < names.size(); i++) {
            int y = top + i * lane;
            double end = i == winner ? 1 : 0.72 + (i * 7 % names.size()) * 0.2 / names.size();
            double p = end * t + Math.sin(t * 12 + i * 2) * 0.07 * Math.sin(Math.PI * t);
            p = Math.max(0, Math.min(i == winner ? 1 : 0.96, p));
            int x = left + (int) (p * (right - left));
            g.fill(left, y, right, y + 17, horse ? 0xAA5A3D1E : 0xAA1D4E89);
            if (horse) {
                g.fill(x, y + 6, x + 10, y + 12, 0xFFC68642);
                g.fill(x + 9, y + 2, x + 13, y + 8, 0xFFC68642);
                g.fill(x + 1, y + 12, x + 3, y + 16, 0xFF3B2410);
                g.fill(x + 8, y + 12, x + 10, y + 16, 0xFF3B2410);
            } else {
                g.fill(x, y + 9, x + 14, y + 14, 0xFFB5763A);
                g.fill(x + 6, y + 2, x + 8, y + 9, 0xFFFFFFFF);
            }
            g.text(font, names.get(i), left + 4, y + 4, 0xFFFFFFFF);
        }
        g.text(font, "FINISH", right - 38, top - 16, 0xFFFFFFFF);
    }
}
