package sk.streamgive;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Animacie piatich hier. */
public final class GameArt {
    private GameArt() { }

    private static void card(GuiGraphicsExtractor g, Font font, String name, String state, int x, int y, int color) {
        int w = 10 + font.width(name) + (state.isEmpty() ? 0 : font.width(state) + 8);
        g.fill(x - w / 2, y, x + w / 2, y + 16, color);
        g.fill(x - w / 2 + 2, y + 2, x - w / 2 + 14, y + 14, Skins.color(name));
        g.text(font, name, x - w / 2 + 18, y + 4, 0xFFFFFFFF);
        if (!state.isEmpty()) g.text(font, state, x - w / 2 + 24 + font.width(name), y + 4, 0xFFFFDDDD);
    }

    public static void render(GuiGraphicsExtractor g, Font font, int width, int height) {
        List<String> names = new ArrayList<>(Round.playerNames());
        int cx = width / 2, cy = height / 2;
        g.centeredText(font, Round.game().toUpperCase(), cx, 14, 0xFFFFD700);
        if (names.isEmpty()) {
            g.centeredText(font, "Waiting for entries", cx, cy, 0xFFFFFFFF);
            return;
        }
        long seed = Round.seed() * 17L;
        int win = Round.pick(names.size(), seed);
        float t = Round.progress();
        switch (Round.game()) {
            case "Red Light Green Light" -> traffic(g, font, width, height, names, win, t);
            case "Escape the Police" -> police(g, font, width, height, cx, cy, names, win, t);
            case "Spin the Wheel" -> wheel(g, font, width, height, cx, cy, names, win, t);
            case "Floor is Lava" -> lava(g, font, width, height, cx, cy, names, win, t);
            default -> sumo(g, font, width, height, cx, cy, names, win, t);
        }
    }

    /** Cervena stoji, zelena bezi. */
    private static void traffic(GuiGraphicsExtractor g, Font font, int width, int height, List<String> names, int winner, float t) {
        boolean green = ((int) (Round.now() / 700)) % 2 == 0;
        int cx = width / 2;
        g.fill(cx - 130, 36, cx - 50, 76, green ? 0xFF22AA22 : 0xFF331111);
        g.fill(cx + 50, 36, cx + 130, 76, green ? 0xFF331111 : 0xFFFF2222);
        g.centeredText(font, green ? "GREEN LIGHT - RUN" : "RED LIGHT - FREEZE", cx, 86, green ? 0xFF55FF55 : 0xFFFF5555);
        for (int i = 0; i < names.size(); i++) {
            int y = 112 + i * Math.max(20, Math.min(26, (height - 170) / Math.max(1, names.size())));
            boolean caught = i != winner && t > 0.45f + i * 0.05f;
            int x = caught ? 70 : 70 + (int) ((1 - t) * (width - 160));
            card(g, font, names.get(i), caught ? "CAUGHT" : "", x, y, caught ? 0xAAFF3333 : 0xAA33AA33);
        }
        g.text(font, "FINISH", width - 66, 96, 0xFFFFFFFF);
    }

    /** Policia sa zvieraju okolo hracov. */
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
            card(g, font, "Police", "", cx + (int) (Math.cos(a) * radius), cy + (int) (Math.sin(a) * radius * 0.8), 0xAA3355FF);
        }
        g.centeredText(font, "Closing in: " + (int) (t * 100) + "%", cx, height - 40, 0xFFFFFFFF);
    }

    /** Koleso sa toci a zastavi. */
    private static void wheel(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                              List<String> names, int winner, float t) {
        int n = Math.max(1, names.size());
        int active = (int) Math.floor((1 - Math.pow(1 - t, 3)) * (n * 6 + winner)) % n;
        int r = Math.max(50, Math.min(140, cy - 70));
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

    /** Lava stupa zospodu. */
    private static void lava(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                             List<String> names, int winner, float t) {
        int lavaTop = height - (int) (height * (0.25f + t * 0.6f));
        g.fill(0, lavaTop, width, height, 0xAAFF4400);
        g.fill(0, lavaTop, width, lavaTop + 5, 0xFFFFAA00);
        g.text(font, "FLOOR IS LAVA", 12, 34, 0xFFFF6600);
        for (int i = 0; i < names.size(); i++) {
            int col = i % 6, row = i / 6;
            int x = 60 + col * 90;
            int top = 70 + row * 26;
            int y = top + (int) ((height - 90 - top) * t);
            boolean burned = y > lavaTop - 10;
            card(g, font, names.get(i), burned ? "BURNED" : "", x, burned ? lavaTop - 8 : y,
                    burned ? 0xAAFF3333 : 0xAA33AA33);
        }
        g.centeredText(font, "Safe: " + Math.max(0, names.size() - (int) (t * names.size())) + " / " + names.size(),
                cx, height - 34, 0xFFFFFFFF);
    }

    /** Sumo: kruh sa zmensuje. */
    private static void sumo(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                             List<String> names, int winner, float t) {
        int ring = (int) (Math.min(cx, cy) * (1 - t * 0.65f));
        g.fill(cx - ring, cy - ring, cx + ring, cy + ring, 0xAA8B6231);
        g.fill(cx - ring - 4, cy - ring - 4, cx + ring + 4, cy - ring, 0xFF6B4A16);
        g.fill(cx - ring - 4, cy + ring, cx + ring + 4, cy + ring + 4, 0xFF6B4A16);
        for (int i = 0; i < names.size(); i++) {
            double a = 2 * Math.PI * i / Math.max(1, names.size());
            float r = ring * 0.85f;
            int x = cx + (int) (Math.cos(a) * r);
            int y = cy + (int) (Math.sin(a) * r);
            boolean out = i != winner && t > 0.45f + i * 0.05f;
            card(g, font, names.get(i), out ? "OUT" : "", x, y, out ? 0xAAFF3333 : 0xAA33AA33);
        }
        g.centeredText(font, "Ring: " + (ring * 2), cx, height - 34, 0xFFFFFFFF);
    }
}
