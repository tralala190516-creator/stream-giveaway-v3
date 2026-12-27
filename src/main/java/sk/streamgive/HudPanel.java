package sk.streamgive;

import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Panel v pravom hornom rohu: GIVEAWAY, odpocet, LIVE, prize, zoznam hracov. */
public final class HudPanel {
    private static final int BG = 0xCC101018;
    private static final int LINE = 0xFF33B5E5;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int DIM = 0xFF9AA0A6;
    private static final int GREEN = 0xFF55FF55;
    private static final int RED = 0xFFFF5555;
    private static final int PINK = 0xFFFF66CC;

    private static final int W = 178;

    private HudPanel() { }

    /** Vyska panelu podla poctu riadkov. */
    private static int height(int rows) {
        return 74 + rows * 12 + 14;
    }

    public static void render(GuiGraphicsExtractor g, Font font, int width) {
        if (!Round.live && !Round.finished) return;
        List<String> names = Round.playerNames();
        int shown = Math.min(names.size(), 7);
        int x = width - W - 6;
        int y = 6;
        int h = height(shown);

        g.fill(x, y, x + W, y + h, BG);
        g.fill(x, y, x + W, y + 1, LINE);
        g.fill(x, y + h - 1, x + W, y + h, LINE);
        g.fill(x, y, x + 1, y + h, LINE);
        g.fill(x + W - 1, y, x + W, y + h, LINE);

        g.text(font, "GIVEAWAY", x + 6, y + 6, LINE);
        g.text(font, "Entries: " + Round.entries(), x + W - 6 - font.width("Entries: " + Round.entries()), y + 6, WHITE);

        g.text(font, Round.countdown(), x + 6, y + 20, WHITE);

        if (Round.live) {
            int lw = font.width("LIVE") + 6;
            g.fill(x + W - lw - 6, y + 16, x + W - 6, y + 30, RED);
            g.text(font, "LIVE", x + W - lw - 3, y + 20, WHITE);
        } else if (Round.finished) {
            g.text(font, "FINISHED", x + W - 6 - font.width("FINISHED"), y + 20, GREEN);
        }

        g.text(font, "Type in chat", x + 6, y + 36, DIM);
        g.text(font, Round.joinCommand, x + 6, y + 47, PINK);

        int barY = y + 62;
        g.fill(x + 6, barY, x + W - 6, barY + 5, 0xFF2A2A38);
        int done = (int) ((W - 12) * Round.progress());
        g.fill(x + 6, barY, x + 6 + done, barY + 5, LINE);

        g.text(font, "Prize: " + Round.prize, x + 6, y + 70, WHITE);

        int rowY = y + 82;
        Map<String, Long> list = Round.players();
        int i = 0;
        for (String name : list.keySet()) {
            if (i >= shown) break;
            g.text(font, name, x + 6, rowY + i * 12, WHITE);
            String age = Round.ageText(name);
            g.text(font, age, x + W - 6 - font.width(age), rowY + i * 12, DIM);
            i++;
        }
        if (names.size() > shown) {
            String more = "+" + (names.size() - shown) + " More";
            g.text(font, more, x + 6, rowY + shown * 12 + 2, DIM);
        }
    }
}
