package sk.givez;

import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Panel v pravom hornom rohu: GIVEAWAY, odpocet, LIVE, prize a zoznam hracov. */
public final class Panel {
    private static final int BG = 0xCC101018;
    private static final int LINE = 0xFF33B5E5;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int DIM = 0xFF9AA0A6;
    private static final int GREEN = 0xFF55FF55;
    private static final int RED = 0xFFFF5555;
    private static final int PINK = 0xFFFF66CC;

    public static final int W = 178;

    private Panel() { }

    public static int height(int rows) { return 84 + rows * 12 + 14; }

    /** Vykresli panel na jeho mieste. */
    public static void render(GuiGraphicsExtractor g, Font font, int width) {
        if (!Zone.live && !Zone.finished) return;
        if (!Zone.panelPlaced) {
            Zone.panelX = width - W - 6;
            Zone.panelY = 6;
        }
        draw(g, font, Zone.panelX, Zone.panelY);
    }

    /** Vykresli panel na zadanom mieste (pouziva sa pri presuvani). */
    public static void draw(GuiGraphicsExtractor g, Font font, int x, int y) {
        List<String> names = Zone.playerNames();
        int shown = Math.min(names.size(), 7);
        int h = height(shown);

        g.fill(x, y, x + W, y + h, BG);
        g.fill(x, y, x + W, y + 1, LINE);
        g.fill(x, y + h - 1, x + W, y + h, LINE);
        g.fill(x, y, x + 1, y + h, LINE);
        g.fill(x + W - 1, y, x + W, y + h, LINE);

        g.text(font, "GIVEAWAY", x + 6, y + 6, LINE);
        String entries = "Entries: " + Zone.entries();
        g.text(font, entries, x + W - 6 - font.width(entries), y + 6, WHITE);

        g.text(font, Zone.countdown(), x + 6, y + 20, WHITE);
        if (Zone.live) {
            int lw = font.width("LIVE") + 6;
            g.fill(x + W - lw - 6, y + 16, x + W - 6, y + 30, RED);
            g.text(font, "LIVE", x + W - lw - 3, y + 20, WHITE);
        } else if (Zone.finished) {
            g.text(font, "FINISHED", x + W - 6 - font.width("FINISHED"), y + 20, GREEN);
        }

        g.text(font, "Type in chat", x + 6, y + 36, DIM);
        g.text(font, Zone.joinCommand, x + 6, y + 47, PINK);

        int barY = y + 62;
        g.fill(x + 6, barY, x + W - 6, barY + 5, 0xFF2A2A38);
        int done = (int) ((W - 12) * Zone.progress());
        g.fill(x + 6, barY, x + 6 + done, barY + 5, LINE);

        g.text(font, "Prize: " + Zone.prize, x + 6, y + 70, WHITE);

        int rowY = y + 84;
        Map<String, Long> list = Zone.players();
        int i = 0;
        for (String name : list.keySet()) {
            if (i >= shown) break;
            g.text(font, name, x + 6, rowY + i * 12, WHITE);
            String age = Zone.ageText(name);
            g.text(font, age, x + W - 6 - font.width(age), rowY + i * 12, DIM);
            i++;
        }
        if (names.size() > shown) {
            g.text(font, "+" + (names.size() - shown) + " More", x + 6, rowY + shown * 12 + 2, DIM);
        }
    }

    /** Pri presuvani sa nakresli nahradny ram, aby bolo vidiet kam ide. */
    public static void ghost(GuiGraphicsExtractor g, Font font, int x, int y) {
        int h = height(Math.min(Zone.entries(), 7));
        g.fill(x, y, x + W, y + h, 0x66FFFFFF);
        g.fill(x, y, x + W, y + 1, LINE);
        g.fill(x, y + h - 1, x + W, y + h, LINE);
        g.fill(x, y, x + 1, y + h, LINE);
        g.fill(x + W - 1, y, x + W, y + h, LINE);
    }

    public static boolean inside(double mx, double my, int x, int y) {
        int h = height(Math.min(Zone.entries(), 7));
        return mx >= x && mx <= x + W && my >= y && my <= y + h;
    }
}
