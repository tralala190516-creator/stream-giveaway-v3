package sk.givez;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Konfety a meno vyhercu. */
public final class Fx {
    private static final List<Piece> PIECES = new ArrayList<>();
    private static final int[] COLORS = {0xFFFFD700, 0xFFFF5555, 0xFF55FF55, 0xFF55AAFF, 0xFFFF55FF, 0xFFFFFFFF};
    private static final Random RANDOM = new Random();
    private static long start;
    private static long lastFrame;
    private static boolean on;

    private static class Piece {
        float x, y, vy, vx, spin;
        int color;
    }

    private Fx() { }

    public static void start() {
        PIECES.clear();
        for (int i = 0; i < 90; i++) {
            Piece p = new Piece();
            p.x = RANDOM.nextFloat();
            p.y = -RANDOM.nextFloat();
            p.vy = 0.15f + RANDOM.nextFloat() * 0.25f;
            p.vx = (RANDOM.nextFloat() - 0.5f) * 0.08f;
            p.spin = RANDOM.nextFloat() * 6.28f;
            p.color = COLORS[RANDOM.nextInt(COLORS.length)];
            PIECES.add(p);
        }
        start = Zone.now();
        lastFrame = 0;
        on = true;
    }

    public static void stop() {
        on = false;
        PIECES.clear();
    }

    public static boolean on() { return on; }

    public static void tick() {
        if (!on) return;
        long now = Zone.now();
        float dt = lastFrame == 0 ? 0.016f : Math.min(0.1f, (now - lastFrame) / 1000f);
        lastFrame = now;
        if (now - start > 3500) {
            stop();
            return;
        }
        for (Piece p : PIECES) {
            p.y += p.vy * dt;
            p.x += p.vx * dt;
            p.spin += 0.12f;
            if (p.y > 1.1f) {
                p.y = -0.05f;
                p.x = RANDOM.nextFloat();
            }
        }
    }

    public static void confetti(GuiGraphicsExtractor g, int width, int height) {
        if (!on) return;
        for (Piece c : PIECES) {
            int x = (int) (c.x * width), y = (int) (c.y * height);
            g.fill(x, y, x + 3 + (int) (Math.abs(Math.cos(c.spin)) * 3), y + 4, c.color);
        }
    }

    public static void banner(GuiGraphicsExtractor g, Font font, int width, int height, String winner) {
        if (!on || winner.isEmpty()) return;
        confetti(g, width, height);
        int cx = width / 2, cy = height / 2;
        int color = (Zone.now() / 120) % 2 == 0 ? 0xFFFFD700 : 0xFFFFFFFF;
        g.centeredText(font, "WINNER: " + winner, cx, cy, color);
    }
}
