package sk.givez;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;

/** Male pomocky pre kreslenie. */
public final class Skins {
    private Skins() { }

    public static int color(String name) {
        int h = Math.abs(name.hashCode());
        return 0xFF000000
                | ((70 + (h & 0x7F)) << 16)
                | ((70 + ((h >> 8) & 0x7F)) << 8)
                | (70 + ((h >> 16) & 0x7F));
    }

    public static void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }
}
