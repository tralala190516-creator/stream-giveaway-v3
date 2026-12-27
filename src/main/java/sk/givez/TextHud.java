package sk.givez;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Text, ktory si napises, sa ukaze na obrazovke a da sa posuvat. */
public final class TextHud {
    private TextHud() { }

    public static void render(GuiGraphicsExtractor g, Font font) {
        if (!Zone.textVisible || Zone.screenText.isBlank()) return;
        String text = Zone.screenText;
        int w = font.width(text);
        g.fill(Zone.textX - 6, Zone.textY - 4, Zone.textX + w + 6, Zone.textY + 12, 0x99000000);
        g.text(font, text, Zone.textX, Zone.textY, 0xFFFFFFFF);
    }

    public static void ghost(GuiGraphicsExtractor g, Font font, int x, int y, String text) {
        int w = font.width(text);
        g.fill(x - 6, y - 4, x + w + 6, y + 12, 0x66FFFFFF);
        g.text(font, text, x, y, 0xFF101018);
    }

    public static boolean inside(double mx, double my, Font font) {
        int w = font.width(Zone.screenText);
        return mx >= Zone.textX - 6 && mx <= Zone.textX + w + 6
                && my >= Zone.textY - 4 && my <= Zone.textY + 12;
    }
}
