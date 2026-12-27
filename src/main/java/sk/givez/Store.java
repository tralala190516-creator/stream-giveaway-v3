package sk.givez;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.client.Minecraft;

/** Ulozenie nastaveni na disk. */
public final class Store {
    private Store() { }

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("giveawayzone.properties");
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("prize", Zone.prize);
        p.setProperty("duration", String.valueOf(Zone.duration));
        p.setProperty("join", Zone.joinCommand);
        p.setProperty("channel", Zone.channel);
        p.setProperty("platform", String.valueOf(Zone.platform));
        p.setProperty("game", Zone.game());
        p.setProperty("text", Zone.screenText);
        p.setProperty("textX", String.valueOf(Zone.textX));
        p.setProperty("textY", String.valueOf(Zone.textY));
        p.setProperty("textVisible", String.valueOf(Zone.textVisible));
        p.setProperty("panelX", String.valueOf(Zone.panelX));
        p.setProperty("panelY", String.valueOf(Zone.panelY));
        p.setProperty("panelPlaced", String.valueOf(Zone.panelPlaced));
        try {
            Files.createDirectories(file().getParent());
            try (OutputStream out = Files.newOutputStream(file())) {
                p.store(out, "Giveaway Zone");
            }
        } catch (Exception e) {
            // ked sa nepodari ulozit, mod funguje dalej
        }
    }

    public static void load() {
        if (!Files.isRegularFile(file())) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file())) {
            p.load(in);
        } catch (Exception e) {
            return;
        }
        Zone.prize = p.getProperty("prize", Zone.prize);
        Zone.joinCommand = p.getProperty("join", Zone.joinCommand);
        Zone.channel = p.getProperty("channel", Zone.channel);
        Zone.screenText = p.getProperty("text", Zone.screenText);
        Zone.textVisible = bool(p, "textVisible", Zone.textVisible);
        Zone.panelPlaced = bool(p, "panelPlaced", Zone.panelPlaced);
        Zone.duration = num(p, "duration", Zone.duration);
        Zone.platform = num(p, "platform", Zone.platform);
        Zone.textX = num(p, "textX", Zone.textX);
        Zone.textY = num(p, "textY", Zone.textY);
        Zone.panelX = num(p, "panelX", Zone.panelX);
        Zone.panelY = num(p, "panelY", Zone.panelY);
        String game = p.getProperty("game", Zone.game());
        for (int i = 0; i < Zone.GAMES.length; i++) {
            if (Zone.GAMES[i].equals(game)) Zone.gameIndex = i;
        }
    }

    private static boolean bool(Properties p, String key, boolean fallback) {
        String value = p.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value);
    }

    private static int num(Properties p, String key, int fallback) {
        try {
            return Integer.parseInt(p.getProperty(key, String.valueOf(fallback)).trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
