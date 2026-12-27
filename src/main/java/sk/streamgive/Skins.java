package sk.streamgive;

import net.minecraft.client.Minecraft;

/** Farby hracov a drobne pomocky. */
public final class Skins {
    private Skins() { }

    public static int color(String name) {
        int h = Math.abs(name.hashCode());
        return 0xFF000000
                | ((70 + (h & 0x7F)) << 16)
                | ((70 + ((h >> 8) & 0x7F)) << 8)
                | (70 + ((h >> 16) & 0x7F));
    }

    public static int width(String text) {
        return Minecraft.getInstance().font.width(text);
    }
}
