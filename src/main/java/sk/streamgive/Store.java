package sk.streamgive;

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
        return Minecraft.getInstance().gameDirectory.toPath().resolve("streamgive.properties");
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("prize", Round.prize);
        p.setProperty("duration", String.valueOf(Round.duration));
        p.setProperty("joincmd", Round.joinCommand);
        p.setProperty("platform", String.valueOf(Round.platform));
        p.setProperty("channel", Round.channel);
        p.setProperty("game", Round.game());
        p.setProperty("hud", String.valueOf(Round.hud));
        try {
            Files.createDirectories(file().getParent());
            try (OutputStream out = Files.newOutputStream(file())) {
                p.store(out, "Stream Giveaway");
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
        Round.prize = p.getProperty("prize", Round.prize);
        Round.joinCommand = p.getProperty("joincmd", Round.joinCommand);
        Round.channel = p.getProperty("channel", Round.channel);
        String hud = p.getProperty("hud");
        if (hud != null) Round.hud = Boolean.parseBoolean(hud);
        try {
            Round.duration = Integer.parseInt(p.getProperty("duration", String.valueOf(Round.duration)));
            Round.platform = Integer.parseInt(p.getProperty("platform", "0"));
        } catch (NumberFormatException e) {
            // ponechame predvolene hodnoty
        }
        String game = p.getProperty("game", Round.game());
        for (int i = 0; i < Round.GAMES.length; i++) {
            if (Round.GAMES[i].equals(game)) Round.gameIndex = i;
        }
    }
}
